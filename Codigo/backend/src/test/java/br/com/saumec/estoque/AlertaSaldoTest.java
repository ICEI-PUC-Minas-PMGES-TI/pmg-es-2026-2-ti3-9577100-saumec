package br.com.saumec.estoque;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.usuario.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// RF30 (T4): alerta de saldo em estoque para o comprador.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AlertaSaldoTest {

    @Autowired MockMvc mvc;
    @Autowired AlertaSaldoService service;
    @Autowired MaterialCatalogoRepository materiais;
    @Autowired MovimentacaoEstoqueRepository movimentacoes;
    @Autowired SolicitacaoRepository solicitacoes;
    @Autowired UsuarioRepository usuarios;

    @Test
    void avisaQuandoHaSaldoAntesDaCompra() {
        var material = material("RF30 Material com saldo");
        movimentar(material, MovimentacaoEstoque.ENTRADA, 10);
        movimentar(material, MovimentacaoEstoque.BAIXA, 2);
        var solicitacao = solicitacao(material, "RF30 Material com saldo", 5, "Pendente");

        assertThat(alertaDe(solicitacao)).hasValueSatisfying(alerta -> {
            assertThat(alerta.saldo()).isEqualTo(8);
            assertThat(alerta.unidade()).isEqualTo("unidades");
            assertThat(alerta.saldoSuficiente()).isTrue();
        });
    }

    @Test
    void saldoMenorQueOPedidoAindaAvisaMasNaoESuficiente() {
        var material = material("RF30 Saldo parcial");
        movimentar(material, MovimentacaoEstoque.ENTRADA, 3);
        var solicitacao = solicitacao(material, "RF30 Saldo parcial", 10, "Cotado");

        assertThat(alertaDe(solicitacao)).hasValueSatisfying(alerta ->
                assertThat(alerta.saldoSuficiente()).isFalse());
    }

    @Test
    void naoAvisaDepoisDaAprovacaoNemSemSaldo() {
        var comSaldo = material("RF30 Ja aprovado");
        movimentar(comSaldo, MovimentacaoEstoque.ENTRADA, 10);
        var aprovada = solicitacao(comSaldo, "RF30 Ja aprovado", 1, "Aprovado");
        var comprada = solicitacao(comSaldo, "RF30 Ja aprovado", 1, "Compra realizada");

        var zerado = material("RF30 Saldo zerado");
        movimentar(zerado, MovimentacaoEstoque.ENTRADA, 4);
        movimentar(zerado, MovimentacaoEstoque.BAIXA, 4);
        var semSaldo = solicitacao(zerado, "RF30 Saldo zerado", 1, "Pendente");

        assertThat(alertaDe(aprovada)).isEmpty();
        assertThat(alertaDe(comprada)).isEmpty();
        assertThat(alertaDe(semSaldo)).isEmpty();
    }

    @Test
    void solicitacaoAntigaSemCatalogoEncontraOMaterialPeloNome() {
        var material = material("Válvula RF30 Teste");
        movimentar(material, MovimentacaoEstoque.ENTRADA, 6);
        var antiga = solicitacao(null, "VALVULA rf30 teste", 2, "Em análise");

        assertThat(alertaDe(antiga)).hasValueSatisfying(alerta ->
                assertThat(alerta.materialId()).isEqualTo(material.getId()));
    }

    @Test
    void compradorEAdministradorConsultamOsAlertas() throws Exception {
        for (String email : new String[] {"maria@empresa.com", "admin@empresa.com"}) {
            mvc.perform(get("/api/estoque/alertas-saldo").header("Authorization", token(email)))
                    .andExpect(status().isOk());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao@empresa.com", "ana@empresa.com"})
    void perfisSemEstoqueNaoConsultam(String email) throws Exception {
        mvc.perform(get("/api/estoque/alertas-saldo").header("Authorization", token(email)))
                .andExpect(status().isForbidden());
    }

    private Optional<AlertaSaldo> alertaDe(Solicitacao solicitacao) {
        return service.listar().stream()
                .filter(alerta -> alerta.solicitacaoId().equals(solicitacao.getId()))
                .findFirst();
    }

    private MaterialCatalogo material(String nome) {
        var material = new MaterialCatalogo();
        material.setNome(nome);
        material.setDescricao("Material criado pelo teste");
        material.setUnidadeMedida("unidades");
        material.setCategoria("Categoria de teste");
        return materiais.save(material);
    }

    private void movimentar(MaterialCatalogo material, String tipo, int quantidade) {
        var movimentacao = new MovimentacaoEstoque();
        movimentacao.setMaterial(material);
        movimentacao.setTipo(tipo);
        movimentacao.setQuantidade(quantidade);
        movimentacao.setDataMovimentacao(LocalDate.of(2026, 10, 1));
        movimentacoes.save(movimentacao);
    }

    private Solicitacao solicitacao(MaterialCatalogo material, String nome, int quantidade, String status) {
        var solicitacao = new Solicitacao();
        solicitacao.setMaterialCatalogo(material);
        solicitacao.setMaterial(nome);
        solicitacao.setQuantidade(quantidade);
        solicitacao.setStatus(status);
        solicitacao.setDataSolicitacao(LocalDate.of(2026, 10, 1));
        solicitacao.setSolicitante(usuarios.findByEmail("joao@empresa.com").orElseThrow());
        return solicitacoes.save(solicitacao);
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
