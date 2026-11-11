package br.com.saumec.indicadores;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.usuario.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// RF42 (T7): indicadores de compras. Cada teste usa um Projeto/OS próprio
// como filtro, para não depender da massa de dados do data.sql.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class IndicadoresComprasTest {

    @Autowired MockMvc mvc;
    @Autowired IndicadoresComprasService service;
    @Autowired ProjetoOsRepository projetos;
    @Autowired SolicitacaoRepository solicitacoes;
    @Autowired CompraRepository compras;
    @Autowired UsuarioRepository usuarios;

    private final LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));

    @Test
    void contaPendentesEAtrasadosSemContarAtendidos() {
        var projeto = projeto("RF42-CONTA");
        solicitacao(projeto, "Pendente", hoje.minusDays(10), hoje.minusDays(3));
        solicitacao(projeto, "Em análise", hoje.minusDays(10), hoje.plusDays(2));
        solicitacao(projeto, "Aguardando aprovação", hoje.minusDays(10), null);
        solicitacao(projeto, "Entregue", hoje.minusDays(10), hoje.minusDays(5));
        solicitacao(projeto, "Cancelado", hoje.minusDays(10), hoje.minusDays(5));
        solicitacao(projeto, "Pendente", hoje.minusDays(10), hoje);

        var indicadores = service.calcular(null, null, projeto.getId());

        assertThat(indicadores.itensPendentes()).isEqualTo(4);
        assertThat(indicadores.itensAtrasados()).isEqualTo(1);
        assertThat(indicadores.atrasados()).singleElement().satisfies(item -> {
            assertThat(item.diasAtraso()).isEqualTo(3);
            assertThat(item.projetoOs()).isEqualTo("RF42-CONTA");
        });
    }

    @Test
    void prazoMedioVaiDaSolicitacaoAoRecebimento() {
        var projeto = projeto("RF42-PRAZO");
        receber(solicitacao(projeto, "Entregue", LocalDate.of(2026, 10, 1), null), LocalDate.of(2026, 10, 11));
        receber(solicitacao(projeto, "Entregue", LocalDate.of(2026, 10, 1), null), LocalDate.of(2026, 10, 6));
        compra(solicitacao(projeto, "Compra realizada", LocalDate.of(2026, 10, 1), null), null);

        var indicadores = service.calcular(null, null, projeto.getId());

        assertThat(indicadores.comprasRecebidas()).isEqualTo(2);
        assertThat(indicadores.prazoMedioDias()).isEqualTo(7.5);
    }

    @Test
    void semCompraRecebidaNaoInventaPrazoMedio() {
        var projeto = projeto("RF42-VAZIO");
        solicitacao(projeto, "Pendente", hoje, null);

        assertThat(service.calcular(null, null, projeto.getId()).prazoMedioDias()).isNull();
    }

    @Test
    void periodoConsideraADataDaSolicitacao() {
        var projeto = projeto("RF42-PERIODO");
        solicitacao(projeto, "Pendente", LocalDate.of(2026, 9, 30), null);
        solicitacao(projeto, "Pendente", LocalDate.of(2026, 10, 1), null);
        solicitacao(projeto, "Pendente", LocalDate.of(2026, 10, 31), null);
        solicitacao(projeto, "Pendente", LocalDate.of(2026, 11, 1), null);

        var outubro = service.calcular(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), projeto.getId());

        assertThat(outubro.itensPendentes()).isEqualTo(2);
    }

    @Test
    void recusaPeriodoInvertido() {
        assertThatThrownBy(() -> service.calcular(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 1), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void gestorEAdministradorConsultam() throws Exception {
        mvc.perform(get("/api/indicadores-compras")).andExpect(status().isUnauthorized());
        for (String email : new String[] {"rafael@empresa.com", "admin@empresa.com"}) {
            mvc.perform(get("/api/indicadores-compras").header("Authorization", token(email)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.atrasados").isArray());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao@empresa.com", "maria@empresa.com", "carlos@empresa.com", "ana@empresa.com", "pedro@empresa.com"})
    void outrosPerfisNaoAcessam(String email) throws Exception {
        mvc.perform(get("/api/indicadores-compras").header("Authorization", token(email)))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"dataInicial=2026-11-02&dataFinal=2026-11-01", "dataInicial=abc", "projetoOsId=abc"})
    void rejeitaFiltrosInvalidos(String query) throws Exception {
        mvc.perform(get("/api/indicadores-compras?" + query).header("Authorization", token("rafael@empresa.com")))
                .andExpect(status().isBadRequest());
    }

    private ProjetoOs projeto(String codigo) {
        var projeto = new ProjetoOs();
        projeto.setCodigo(codigo);
        projeto.setNome("Projeto de teste");
        projeto.setClienteNome("Cliente de teste");
        return projetos.save(projeto);
    }

    private Solicitacao solicitacao(ProjetoOs projeto, String status, LocalDate data, LocalDate necessidade) {
        var solicitacao = new Solicitacao();
        solicitacao.setMaterial("Material RF42");
        solicitacao.setQuantidade(1);
        solicitacao.setStatus(status);
        solicitacao.setProjetoOs(projeto);
        solicitacao.setDataSolicitacao(data);
        solicitacao.setDataNecessidade(necessidade);
        solicitacao.setSolicitante(usuarios.findByEmail("joao@empresa.com").orElseThrow());
        return solicitacoes.save(solicitacao);
    }

    private void receber(Solicitacao solicitacao, LocalDate recebimento) {
        compra(solicitacao, recebimento);
    }

    private void compra(Solicitacao solicitacao, LocalDate recebimento) {
        var compra = new Compra();
        compra.setSolicitacao(solicitacao);
        compra.setDataPedido(solicitacao.getDataSolicitacao());
        compra.setDataRecebimento(recebimento);
        compras.save(compra);
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
