package br.com.saumec.acompanhamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import br.com.saumec.orcamento.*;
import br.com.saumec.projeto.*;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AcompanhamentoTest {
    @Autowired MockMvc mvc;
    @Autowired AcompanhamentoService service;
    @Autowired ProjetoOsRepository projetos;
    @Autowired OrcamentoComercialRepository cards;
    private final LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));

    @Test
    void mostraEtapaRealPrazoDoCadastroEDiasDeAtraso() {
        var projeto = projeto("RF40-ATRASADO", hoje.minusDays(3));
        card(projeto, "Produção");
        var resposta = service.listar("RF40-ATRASADO", "", "", 0, 10);
        assertThat(resposta.registros()).singleElement().satisfies(r -> {
            assertThat(r.etapa()).isEqualTo("Produção");
            assertThat(r.prazoPrevisto()).isEqualTo(hoje.minusDays(3));
            assertThat(r.situacao()).isEqualTo("Atrasado");
            assertThat(r.diasAtraso()).isEqualTo(3);
        });
        assertThat(resposta.resumoPorEtapa()).containsEntry("Produção", 1L).hasSize(6);
    }

    @Test
    void osHerdaEtapaDoPaiMasUsaSeuProprioPrazo() {
        var pai = projeto("RF40-PAI", hoje.plusDays(3));
        card(pai, "Entrega");
        var os = projeto("RF40-OS", hoje.minusDays(1));
        os.setTipo(TipoProjetoOs.OS); os.setProjetoPai(pai);
        projetos.save(os);
        assertThat(service.listar("RF40-OS", "", "", 0, 10).registros()).singleElement().satisfies(r -> {
            assertThat(r.etapa()).isEqualTo("Entrega");
            assertThat(r.etapaHerdada()).isTrue();
            assertThat(r.diasAtraso()).isEqualTo(1);
        });
    }

    @Test
    void prazoHojeNaoEstaAtrasadoEProjetoSemCardNaoInventaEtapa() {
        projeto("RF40-HOJE", hoje);
        assertThat(service.listar("RF40-HOJE", "Sem etapa", "No prazo", 0, 10).registros())
                .singleElement().satisfies(r -> assertThat(r.diasAtraso()).isZero());
    }

    @Test
    void semPrazoIncluiProjetoSemDataECardSemVinculoMesmoComDataComercial() {
        projeto("RF40-SEM-DATA", null);
        var card = card(null, "Venda");
        card.setClienteNome("RF40-SEM-VINCULO"); card.setDataEntregaAcordada(hoje.minusDays(9)); cards.save(card);
        assertThat(service.listar("RF40-SEM-", "", "Sem prazo", 0, 10).total()).isEqualTo(2);
        assertThat(service.listar("RF40-SEM-VINCULO", "", "", 0, 10).registros()).singleElement()
                .satisfies(r -> { assertThat(r.projetoOsId()).isNull(); assertThat(r.prazoPrevisto()).isNull(); });
    }

    @Test
    void entregaEfetivaOuGarantiaEncerraContagemDeAtraso() {
        var p = projeto("RF40-ENTREGUE", hoje.minusDays(5));
        var c = card(p, "Entrega"); c.setDataEntregaEfetiva(hoje.minusDays(1)); cards.save(c);
        assertThat(service.listar("RF40-ENTREGUE", "", "Atrasado", 0, 10).total()).isZero();
        c.setEtapa("Garantia"); c.setDataEntregaEfetiva(null); cards.save(c);
        assertThat(service.listar("RF40-ENTREGUE", "", "Atrasado", 0, 10).total()).isZero();
    }

    @Test
    void filtrosPaginacaoEResumoConsideramTodosOsResultados() {
        for (int i = 0; i < 13; i++) card(projeto("RF40-PAG-" + i, hoje.minusDays(1)), i < 7 ? "Produção" : "Projeto");
        var primeira = service.listar("rf40-pag", "Produção", "Atrasado", 0, 5);
        assertThat(primeira.total()).isEqualTo(7);
        assertThat(primeira.registros()).hasSize(5);
        assertThat(primeira.resumoPorEtapa()).containsEntry("Produção", 7L).containsEntry("Projeto", 6L);
        var ultima = service.listar("RF40-PAG", "Produção", "Atrasado", 99, 5);
        assertThat(ultima.pagina()).isEqualTo(1);
        assertThat(ultima.registros()).hasSize(2);
        assertThat(service.listar("inexistente", "", "", 0, 10).registros()).isEmpty();
    }

    @Test
    void buscaIgnoraAcentosEEncontraCliente() {
        var p = projeto("RF40-BUSCA", hoje); p.setClienteNome("Indústria São José"); projetos.save(p);
        assertThat(service.listar("industria sao jose", "", "", 0, 10).registros()).singleElement();
    }

    @Test
    void variosCardsDoMesmoProjetoSaoIdentificadosSemEscolhaArbitrariaDeEtapa() {
        var p = projeto("RF40-MULTI", hoje); card(p, "Projeto"); card(p, "Produção");
        var registros = service.listar("RF40-MULTI", "", "", 0, 10).registros();
        assertThat(registros).hasSize(2);
        assertThat(registros).extracting(AcompanhamentoService.Registro::chave).doesNotHaveDuplicates();
    }

    @Test
    void apiExigeLoginELiberaGestorEAdmin() throws Exception {
        mvc.perform(get("/api/acompanhamento-projetos")).andExpect(status().isUnauthorized());
        for (String email : new String[] {"rafael@empresa.com", "admin@empresa.com"})
            mvc.perform(get("/api/acompanhamento-projetos").header("Authorization", token(email)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.resumoPorEtapa").isMap());
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao@empresa.com", "maria@empresa.com", "carlos@empresa.com", "ana@empresa.com", "pedro@empresa.com"})
    void outrosPerfisNaoAcessam(String email) throws Exception {
        mvc.perform(get("/api/acompanhamento-projetos").header("Authorization", token(email)))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"pagina=-1", "tamanho=0", "tamanho=101", "etapa=invalida", "situacao=invalida", "pagina=abc"})
    void rejeitaFiltrosInvalidos(String query) throws Exception {
        mvc.perform(get("/api/acompanhamento-projetos?" + query).header("Authorization", token("rafael@empresa.com")))
                .andExpect(status().isBadRequest());
    }

    private ProjetoOs projeto(String codigo, LocalDate prazo) {
        var p = new ProjetoOs(); p.setCodigo(codigo); p.setNome("Projeto de teste");
        p.setClienteNome("Cliente de teste"); p.setPrazoEntrega(prazo); return projetos.save(p);
    }
    private OrcamentoComercial card(ProjetoOs p, String etapa) {
        var c = new OrcamentoComercial(); c.setProjetoOs(p); c.setClienteNome("Cliente de teste");
        c.setLevantamentoTecnico("Teste"); c.setPrazoEstimadoDias(10); c.setPrecoEstimado(BigDecimal.TEN);
        c.setEtapa(etapa); return cards.save(c);
    }
    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
