package br.com.saumec.notificacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.saumec.solicitacao.SolicitacaoRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NotificacaoTest {

    @Autowired MockMvc mvc;
    @Autowired NotificacaoRepository notificacoes;
    @Autowired SolicitacaoRepository solicitacoes;

    @Test
    void novaSolicitacaoGeraNotificacaoNaoLidaParaOComprador() throws Exception {
        int id = solicitar(bearer("joao@empresa.com"));

        String lista = mvc.perform(get("/api/notificacoes").header("Authorization", bearer("maria@empresa.com")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        List<Integer> ids = JsonPath.read(lista, "$[*].solicitacaoId");
        assertThat(ids).first().isEqualTo(id);
        assertThat((String) JsonPath.read(lista, "$[0].material")).isEqualTo("Cabo elétrico 2,5 mm²");
        assertThat((String) JsonPath.read(lista, "$[0].solicitante")).isEqualTo("João Silva");
        assertThat((String) JsonPath.read(lista, "$[0].dataSolicitacao")).isEqualTo(LocalDate.now().toString());
    }

    @Test
    void notificacaoLidaPorUmCompradorSomeParaOsDemais() throws Exception {
        int id = solicitar(bearer("joao@empresa.com"));
        long notificacaoId = notificacoes.findBySolicitacaoId((long) id).get(0).getId();
        String maria = bearer("maria@empresa.com");

        mvc.perform(put("/api/notificacoes/" + notificacaoId + "/lida").header("Authorization", maria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solicitacaoId").value(id));

        assertThat(notificacoes.findById(notificacaoId).orElseThrow().getLidaPor().getEmail())
                .isEqualTo("maria@empresa.com");
        // O Administrador também vê a lista e já não encontra a notificação lida.
        String lista = mvc.perform(get("/api/notificacoes").header("Authorization", bearer("admin@empresa.com")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        List<Integer> ids = JsonPath.read(lista, "$[*].solicitacaoId");
        assertThat(ids).doesNotContain(id);

        // Ler de novo não troca quem leu primeiro.
        mvc.perform(put("/api/notificacoes/" + notificacaoId + "/lida").header("Authorization", bearer("admin@empresa.com")))
                .andExpect(status().isOk());
        assertThat(notificacoes.findById(notificacaoId).orElseThrow().getLidaPor().getEmail())
                .isEqualTo("maria@empresa.com");
    }

    @Test
    void marcarTodasComoLidasLimpaALista() throws Exception {
        String joao = bearer("joao@empresa.com");
        solicitar(joao);
        solicitar(joao);
        String maria = bearer("maria@empresa.com");

        mvc.perform(put("/api/notificacoes/lidas").header("Authorization", maria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marcadas").value(2));
        mvc.perform(get("/api/notificacoes").header("Authorization", maria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void solicitacaoRecusadaNaoGeraNotificacao() throws Exception {
        long antes = notificacoes.count();
        enviar(post("/api/solicitacoes"), bearer("joao@empresa.com"), """
                {"materialCatalogo": {"id": 5}, "projetoOs": {"id": 1}, "quantidade": 0, "prioridade": "Alta",
                 "dataNecessidade": "%s", "justificativa": "x"}
                """.formatted(LocalDate.now().plusDays(3)))
                .andExpect(status().isBadRequest());
        assertThat(notificacoes.count()).isEqualTo(antes);
    }

    @Test
    void notificacaoInexistenteRetornaNaoEncontrado() throws Exception {
        mvc.perform(put("/api/notificacoes/999999/lida").header("Authorization", bearer("maria@empresa.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void apiExigeLogin() throws Exception {
        mvc.perform(get("/api/notificacoes")).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao@empresa.com", "carlos@empresa.com", "ana@empresa.com", "pedro@empresa.com", "rafael@empresa.com"})
    void outrosPerfisNaoAcessam(String email) throws Exception {
        String token = bearer(email);
        mvc.perform(get("/api/notificacoes").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(put("/api/notificacoes/lidas").header("Authorization", token)).andExpect(status().isForbidden());
    }

    private int solicitar(String token) throws Exception {
        String corpo = enviar(post("/api/solicitacoes"), token, """
                {"materialCatalogo": {"id": 5}, "projetoOs": {"id": 1}, "quantidade": 3, "prioridade": "Alta",
                 "dataNecessidade": "%s", "justificativa": "Teste da notificação"}
                """.formatted(LocalDate.now().plusDays(5)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.id");
    }

    private org.springframework.test.web.servlet.ResultActions enviar(
            MockHttpServletRequestBuilder requisicao, String token, String json) throws Exception {
        return mvc.perform(requisicao.header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String bearer(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
