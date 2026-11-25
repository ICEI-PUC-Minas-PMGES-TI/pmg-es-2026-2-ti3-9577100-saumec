package br.com.saumec.grupo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// RF02 (T8): perfil Gestor. Acompanha projetos e compras, consulta o
// histórico de alterações e não administra usuários, grupos nem compras.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PerfilGestorTest {

    private static final String GESTOR = "rafael@empresa.com";

    @Autowired MockMvc mvc;
    @Autowired GrupoRepository grupos;

    @ParameterizedTest
    @ValueSource(strings = {
        "/api/acompanhamento-projetos",
        "/api/indicadores-compras",
        "/api/historico",
        // Dados que as telas do Gestor também carregam.
        "/api/projetos-os",
        "/api/kanban",
        "/api/kanban/etapas",
        "/api/solicitacoes",
        "/api/materiais",
        "/api/clientes"
    })
    void gestorAcessaSuasTelas(String rota) throws Exception {
        mvc.perform(get(rota).header("Authorization", token(GESTOR)))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "/api/usuarios",
        "/api/grupos",
        "/api/compras/orcamentos-aprovados"
    })
    void gestorNaoAdministraUsuariosGruposNemCompras(String rota) throws Exception {
        mvc.perform(get(rota).header("Authorization", token(GESTOR)))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorTambemConsultaOHistorico() throws Exception {
        mvc.perform(get("/api/historico").header("Authorization", token("admin@empresa.com")))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "joao@empresa.com",
        "maria@empresa.com",
        "carlos@empresa.com",
        "ana@empresa.com",
        "pedro@empresa.com"
    })
    void outrosPerfisNaoConsultamOHistorico(String email) throws Exception {
        mvc.perform(get("/api/historico").header("Authorization", token(email)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value(
                        "Apenas Gestor e Administrador podem consultar o histórico de alterações."));
    }

    @Test
    void historicoExigeLogin() throws Exception {
        mvc.perform(get("/api/historico")).andExpect(status().isUnauthorized());
    }

    @Test
    void grupoGestorTemAsPaginasEsperadas() {
        var gestor = grupos.findAll().stream()
                .filter(grupo -> "Gestor".equals(grupo.getNome()))
                .findFirst()
                .orElseThrow();

        assertThat(gestor.getPaginasPermitidas()).containsExactlyInAnyOrder(
                "chamados-garantia",
                "acompanhamento-projetos",
                "consumo-projetos",
                "comparativo-projetos",
                "indicadores-compras",
                "historico",
                "projetos-os",
                "prazos-internos",
                "apontamento-horas",
                "kanban",
                "painel",
                "catalogo-materiais");
    }

    @Test
    void administradorTemOHistoricoEntreSuasPaginas() {
        var administrador = grupos.findAll().stream()
                .filter(grupo -> "Administrador".equals(grupo.getNome()))
                .findFirst()
                .orElseThrow();

        assertThat(administrador.getPaginasPermitidas())
                .contains("acompanhamento-projetos", "indicadores-compras", "historico");
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
