package br.com.saumec.recebimento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.historico.AcaoHistorico;
import br.com.saumec.historico.HistoricoAlteracao;
import br.com.saumec.historico.HistoricoAlteracaoRepository;
import br.com.saumec.historico.TipoEntidade;
import br.com.saumec.usuario.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

// Divergências no recebimento (Sprint 4, Ana). Usa a compra 1 do data.sql:
// 30 sacos de Cimento CP-II aguardando recebimento. Cada teste é desfeito no final.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RecebimentoServiceTest {

    private static final long COMPRA = 1L;

    @Autowired MockMvc mvc;
    @Autowired RecebimentoService service;
    @Autowired DivergenciaRecebimentoRepository divergencias;
    @Autowired CompraRepository compras;
    @Autowired UsuarioRepository usuarios;
    @Autowired HistoricoAlteracaoRepository historico;

    @Test
    void quantidadeDiferenteSemDescricaoEhRecusada() throws Exception {
        confirmar("{\"quantidadeRecebida\": 25}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Descreva a divergência informada no recebimento."));

        assertThat(divergencias.findByCompra_IdOrderByDataHoraDescIdDesc(COMPRA)).isEmpty();
        assertThat(compras.findById(COMPRA).orElseThrow().getDataRecebimento()).isNull();
    }

    @Test
    void divergenciaComDescricaoGravaOResponsavelLogado() throws Exception {
        confirmar("{\"quantidadeRecebida\": 25, \"descricaoDivergencia\": \"Faltaram 5 sacos na entrega.\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeRecebida").value(25))
                .andExpect(jsonPath("$.solicitacao.status").value("Entregue"));

        List<DivergenciaRecebimento> gravadas = divergencias.findByCompra_IdOrderByDataHoraDescIdDesc(COMPRA);
        assertThat(gravadas).singleElement().satisfies(divergencia -> {
            assertThat(divergencia.getTipo()).isEqualTo(TipoDivergencia.QUANTIDADE_INCORRETA);
            assertThat(divergencia.getQuantidadePedida()).isEqualTo(30);
            assertThat(divergencia.getQuantidadeRecebida()).isEqualTo(25);
            assertThat(divergencia.getResponsavel().getEmail()).isEqualTo("carlos@empresa.com");
        });

        String nomeCarlos = usuarios.findByEmail("carlos@empresa.com").orElseThrow().getNome();

        // O JSON traz só o nome de quem conferiu: nada do usuário nem da compra inteira.
        String resposta = mvc.perform(get("/api/recebimentos/" + COMPRA + "/divergencias")
                        .header("Authorization", token("carlos@empresa.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("QUANTIDADE_INCORRETA"))
                .andExpect(jsonPath("$[0].tipoDescricao").value("Quantidade incorreta"))
                .andExpect(jsonPath("$[0].descricao").value("Faltaram 5 sacos na entrega."))
                .andExpect(jsonPath("$[0].compraId").value((int) COMPRA))
                .andExpect(jsonPath("$[0].responsavelNome").value(nomeCarlos))
                .andReturn().getResponse().getContentAsString();

        assertThat(resposta).doesNotContain("\"responsavel\"", "\"compra\"", "senha", "token", "email");
    }

    @Test
    void recebimentoConfirmadoEntraNoHistorico() throws Exception {
        confirmar("{\"quantidadeRecebida\": 25, \"descricaoDivergencia\": \"Faltaram 5 sacos.\"}")
                .andExpect(status().isOk());

        HistoricoAlteracao registro = historicoDaCompra();
        assertThat(registro.getAcao()).isEqualTo(AcaoHistorico.EDICAO);
        assertThat(registro.getRegistro()).isEqualTo("#001 — Cimento CP-II");
        assertThat(registro.getDescricao())
                .isEqualTo("Recebimento confirmado: 25 de 30 sacos. Divergência: Quantidade incorreta");
        assertThat(registro.getResponsavel().getEmail()).isEqualTo("carlos@empresa.com");
    }

    @Test
    void recebimentoSemDivergenciaNaoGravaDivergencia() throws Exception {
        confirmar("{\"quantidadeRecebida\": 30}").andExpect(status().isOk());

        assertThat(divergencias.findByCompra_IdOrderByDataHoraDescIdDesc(COMPRA)).isEmpty();
        assertThat(historicoDaCompra().getDescricao()).isEqualTo("Recebimento confirmado: 30 de 30 sacos");
    }

    @Test
    void itemIncorretoSemUnidadeAproveitavelMantemACompraPendente() throws Exception {
        confirmar("""
                {"quantidadeRecebida": 0, "tipo": "ITEM_INCORRETO",
                 "descricaoDivergencia": "Chegou cimento CP-V no lugar do CP-II."}
                """).andExpect(status().isOk());

        assertThat(divergencias.findByCompra_IdOrderByDataHoraDescIdDesc(COMPRA))
                .singleElement()
                .satisfies(divergencia -> assertThat(divergencia.getTipo()).isEqualTo(TipoDivergencia.ITEM_INCORRETO));

        Compra compra = compras.findById(COMPRA).orElseThrow();
        assertThat(compra.getDataRecebimento()).isNull();
        assertThat(compra.getSolicitacao().getStatus()).isEqualTo("Compra realizada");

        mvc.perform(get("/api/recebimentos/pendentes").header("Authorization", token("carlos@empresa.com")))
                .andExpect(jsonPath("$[?(@.id == 1)]").isNotEmpty());

        // Nada foi recebido, então nada vai para o histórico de recebimento.
        assertThat(historico.findAllByOrderByDataHoraDescIdDesc())
                .noneMatch(h -> h.getTipoEntidade() == TipoEntidade.COMPRA && Long.valueOf(COMPRA).equals(h.getEntidadeId()));
    }

    @Test
    void quantidadeZeroSoComItemIncorreto() throws Exception {
        confirmar("{\"quantidadeRecebida\": 0, \"tipo\": \"AVARIA\", \"descricaoDivergencia\": \"Sacos rasgados.\"}")
                .andExpect(status().isBadRequest());

        assertThat(divergencias.findByCompra_IdOrderByDataHoraDescIdDesc(COMPRA)).isEmpty();
    }

    @Test
    void quantidadeIncorretaComAQuantidadePedidaEhRecusada() throws Exception {
        confirmar("""
                {"quantidadeRecebida": 30, "tipo": "QUANTIDADE_INCORRETA", "descricaoDivergencia": "Conferir."}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void descricaoLongaNaoQuebraAObservacaoDaCompra() throws Exception {
        String descricao = "Avaria em parte dos sacos. ".repeat(20).trim();

        confirmar("{\"quantidadeRecebida\": 30, \"tipo\": \"AVARIA\", \"descricaoDivergencia\": \"" + descricao + "\"}")
                .andExpect(status().isOk());

        assertThat(divergencias.findByCompra_IdOrderByDataHoraDescIdDesc(COMPRA))
                .singleElement()
                .satisfies(divergencia -> assertThat(divergencia.getDescricao()).isEqualTo(descricao));
        assertThat(compras.findById(COMPRA).orElseThrow().getObservacaoRecebimento()).hasSize(255);
    }

    @Test
    void descricaoAcimaDoLimiteEhRecusadaAntesDeIrAoBanco() throws Exception {
        String descricao = "x".repeat(DivergenciaRecebimento.TAMANHO_DESCRICAO + 1);

        confirmar("{\"quantidadeRecebida\": 30, \"tipo\": \"AVARIA\", \"descricaoDivergencia\": \"" + descricao + "\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirmarSemUsuarioLogadoAindaGravaADivergencia() {
        RecebimentoRequest recebimento = new RecebimentoRequest();
        recebimento.setQuantidadeRecebida(28);
        recebimento.setDescricaoDivergencia("Faltaram 2 sacos.");

        service.confirmar(COMPRA, recebimento);

        assertThat(divergencias.findByCompra_IdOrderByDataHoraDescIdDesc(COMPRA))
                .singleElement()
                .satisfies(divergencia -> {
                    assertThat(divergencia.getResponsavel()).isNull();
                    assertThat(divergencia.getResponsavelNome()).isEqualTo("Sistema");
                });
    }

    @Test
    void divergenciasDeCompraInexistente() throws Exception {
        mvc.perform(get("/api/recebimentos/999999/divergencias").header("Authorization", token("carlos@empresa.com")))
                .andExpect(status().isNotFound());
    }

    private ResultActions confirmar(String json) throws Exception {
        return mvc.perform(post("/api/recebimentos/" + COMPRA + "/confirmar")
                .header("Authorization", token("carlos@empresa.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private HistoricoAlteracao historicoDaCompra() {
        return historico.findAllByOrderByDataHoraDescIdDesc().stream()
                .filter(h -> h.getTipoEntidade() == TipoEntidade.COMPRA && Long.valueOf(COMPRA).equals(h.getEntidadeId()))
                .findFirst()
                .orElseThrow();
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
