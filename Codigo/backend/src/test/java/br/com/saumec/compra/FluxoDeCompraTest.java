package br.com.saumec.compra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

// Ciclo completo pela API: solicitacao -> cotacao -> aprovacao -> compra -> recebimento -> saldo.
// Cobre as falhas B03, B04, B05 e B11 do plano de reparos.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxoDeCompraTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void cicloCompletoAumentaOSaldoDoMaterialDoCatalogo() throws Exception {
        String joao = bearer("joao@empresa.com");
        String maria = bearer("maria@empresa.com");
        String carlos = bearer("carlos@empresa.com");

        long saldoAntes = saldo(carlos, "Cabo elétrico 2,5 mm²");

        // 1. Funcionario pede 10 metros do material 5 do catalogo.
        String solicitacao = corpo(enviar(post("/api/solicitacoes"), joao, """
                {"materialCatalogo": {"id": 5}, "setorProjeto": "Reforma Galpão A", "quantidade": 10,
                 "prioridade": "Alta", "dataNecessidade": "%s", "justificativa": "Teste do fluxo"}
                """.formatted(LocalDate.now().plusDays(10)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Pendente"))
                .andExpect(jsonPath("$.material").value("Cabo elétrico 2,5 mm²"))
                .andExpect(jsonPath("$.unidade").value("metros")));
        int id = JsonPath.read(solicitacao, "$.id");

        // 2. Comprador registra duas cotacoes.
        enviar(post("/api/solicitacoes/" + id + "/cotacoes"), maria, """
                {"fornecedor": {"id": 2}, "valorUnitario": 4.10, "prazoEntrega": 2, "condicaoPagamento": "À vista"}
                """).andExpect(status().isOk());
        String cotacao = corpo(enviar(post("/api/solicitacoes/" + id + "/cotacoes"), maria, """
                {"fornecedor": {"id": 1}, "valorUnitario": 3.50, "prazoEntrega": 4, "condicaoPagamento": "30 dias"}
                """).andExpect(status().isOk()));
        int idCotacao = JsonPath.read(cotacao, "$.id");

        mockMvc.perform(get("/api/solicitacoes/" + id + "/cotacoes").header("Authorization", maria))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].valorUnitario").value(3.50));

        // 3. Aprova a mais barata.
        enviar(post("/api/solicitacoes/" + id + "/cotacoes/" + idCotacao + "/aprovar"), maria, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Aprovado"))
                .andExpect(jsonPath("$.cotacao.fornecedorId").value(1))
                .andExpect(jsonPath("$.cotacao.dataAprovacao").value(LocalDate.now().toString()));

        // 4. Registra a compra, ja ligada ao fornecedor cadastrado.
        String compra = corpo(enviar(post("/api/compras"), maria, """
                {"dataPedido": "%s", "valorUnitarioFinal": 3.50, "previsaoEntrega": "%s", "solicitacao": {"id": %d}}
                """.formatted(LocalDate.now(), LocalDate.now().plusDays(4), id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fornecedor.id").value(1))
                .andExpect(jsonPath("$.solicitacao.status").value("Compra realizada")));
        int idCompra = JsonPath.read(compra, "$.id");

        // Item ja comprado nao aceita nova cotacao (antes, voltava para "Cotado" e o pedido sumia).
        enviar(post("/api/solicitacoes/" + id + "/cotacoes"), maria, """
                {"fornecedor": {"id": 1}, "valorUnitario": 1, "prazoEntrega": 1, "condicaoPagamento": "À vista"}
                """).andExpect(status().isConflict());

        // 5. Almoxarifado recebe e o saldo aumenta.
        enviar(post("/api/recebimentos/" + idCompra + "/confirmar"), carlos, "{\"quantidadeRecebida\": 10}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solicitacao.status").value("Entregue"));

        assertThat(saldo(carlos, "Cabo elétrico 2,5 mm²")).isEqualTo(saldoAntes + 10);
    }

    @Test
    void solicitacaoPrecisaDeMaterialDoCatalogoEDataFutura() throws Exception {
        String joao = bearer("joao@empresa.com");

        enviar(post("/api/solicitacoes"), joao, """
                {"material": "Cabo qualquer", "setorProjeto": "Teste", "quantidade": 1, "prioridade": "Alta",
                 "dataNecessidade": "%s", "justificativa": "x"}
                """.formatted(LocalDate.now().plusDays(1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Selecione o material no catálogo."));

        enviar(post("/api/solicitacoes"), joao, """
                {"materialCatalogo": {"id": 5}, "setorProjeto": "Teste", "quantidade": 1, "prioridade": "Alta",
                 "dataNecessidade": "%s", "justificativa": "x"}
                """.formatted(LocalDate.now().minusDays(1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statusSoMudaPorTransicaoValida() throws Exception {
        String maria = bearer("maria@empresa.com");

        enviar(put("/api/solicitacoes/23/status"), maria, "{\"status\": \"qualquer coisa\"}")
                .andExpect(status().isBadRequest());

        enviar(put("/api/solicitacoes/23/status"), maria, "{\"status\": \"Entregue\"}")
                .andExpect(status().isConflict());

        enviar(put("/api/solicitacoes/23/status"), maria, "{\"status\": \"Em análise\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Em análise"));
    }

    @Test
    void previsaoDeEntregaNaoPodeSerAntesDoPedido() throws Exception {
        enviar(post("/api/compras"), bearer("maria@empresa.com"), """
                {"dataPedido": "2026-10-10", "valorUnitarioFinal": 10, "previsaoEntrega": "2026-10-01", "solicitacao": {"id": 24}}
                """).andExpect(status().isBadRequest());
    }

    private ResultActions enviar(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder requisicao,
            String token,
            String json) throws Exception {

        return mockMvc.perform(requisicao.header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private String corpo(ResultActions resultado) throws Exception {
        return resultado.andReturn().getResponse().getContentAsString();
    }

    private long saldo(String token, String material) throws Exception {
        String resposta = mockMvc.perform(get("/api/estoque").param("busca", material).header("Authorization", token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Number valor = JsonPath.read(resposta, "$.itens[0].saldo");
        return valor.longValue();
    }

    private String bearer(String email) throws Exception {
        String resposta = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return "Bearer " + JsonPath.read(resposta, "$.token");
    }

}
