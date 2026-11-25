package br.com.saumec.kanban;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

// T6 — Painel Kanban (RF09, RF10, RF11, RF12).
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class KanbanTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Test
    void cardPercorreAsSeisEtapasSoComOsCamposDeCadaEtapaPreenchidos() throws Exception {
        String ana = bearer("ana@empresa.com");
        String admin = bearer("admin@empresa.com");
        int id = criarOrcamento(ana);

        mockMvc.perform(get("/api/kanban").header("Authorization", ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orcamento.id").value(id))
                .andExpect(jsonPath("$[0].orcamento.etapa").value("Orçamento"))
                .andExpect(jsonPath("$[0].pendencias[0]").value("Desfecho Ganho"))
                .andExpect(jsonPath("$[0].proximaEtapa").value("Venda"));

        avancar(id, ana).andExpect(status().isBadRequest());
        salvarDesfecho("/api/kanban", id, ana, "{\"desfecho\": \"GANHO\"}").andExpect(status().isOk());
        avancar(id, ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.orcamento.etapa").value("Venda"))
                .andExpect(jsonPath("$.pendencias", hasSize(3)));

        // RF11: sem os dados da venda o card não sai da etapa.
        avancar(id, ana).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro", containsString("Número do contrato")));

        salvarDados(id, ana, "{\"numeroContrato\": \"CT-2026-015\", \"valorVenda\": 84500.00, \"dataEntregaAcordada\": \""
                + LocalDate.now().plusDays(60) + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendencias", hasSize(0)));
        avancar(id, ana).andExpect(jsonPath("$.orcamento.etapa").value("Projeto"));

        avancar(id, ana).andExpect(status().isBadRequest());
        salvarDados(id, ana, "{\"projetoOsId\": 1}").andExpect(jsonPath("$.orcamento.projetoOs.codigo").value("PROJ-001"));
        avancar(id, ana).andExpect(jsonPath("$.orcamento.etapa").value("Produção"));

        // Produção só termina com os prazos internos do projeto definidos (T5).
        avancar(id, ana).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro", containsString("Prazos internos")));
        mockMvc.perform(put("/api/projetos-os/1/prazos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"setor\": \"Produção\", \"prazo\": \"" + LocalDate.now().plusDays(20) + "\"}]"))
                .andExpect(status().isOk());
        avancar(id, ana).andExpect(jsonPath("$.orcamento.etapa").value("Entrega"));

        salvarDados(id, ana, "{\"dataEntregaEfetiva\": \"" + LocalDate.now().plusDays(1) + "\"}")
                .andExpect(status().isBadRequest());
        salvarDados(id, ana, "{\"dataEntregaEfetiva\": \"" + LocalDate.now() + "\"}").andExpect(status().isOk());
        avancar(id, ana).andExpect(jsonPath("$.orcamento.etapa").value("Garantia"))
                .andExpect(jsonPath("$.proximaEtapa").doesNotExist());

        avancar(id, ana).andExpect(status().isConflict());

        // RF12: cada mudança fica registrada com o responsável.
        mockMvc.perform(get("/api/kanban/" + id + "/historico").header("Authorization", ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].etapaAnterior").value("Orçamento"))
                .andExpect(jsonPath("$[0].etapaNova").value("Venda"))
                .andExpect(jsonPath("$[0].responsavelNome").value("Ana Costa"))
                .andExpect(jsonPath("$[4].etapaNova").value("Garantia"));
    }

    @Test
    void listaCardComProjetoVinculadoDepoisDeRecarregarDoBanco() throws Exception {
        String ana = bearer("ana@empresa.com");
        int id = criarOrcamento(ana);
        salvarDesfecho("/api/orcamentos", id, ana, "{\"desfecho\": \"GANHO\"}").andExpect(status().isOk());
        avancar(id, ana).andExpect(status().isOk());
        salvarDados(id, ana, "{\"numeroContrato\": \"CT-9\", \"valorVenda\": 10, \"dataEntregaAcordada\": \""
                + LocalDate.now().plusDays(5) + "\"}");
        avancar(id, ana);
        salvarDados(id, ana, "{\"projetoOsId\": 2}").andExpect(status().isOk());

        // Sem a sessão em cache o Projeto/OS volta como proxy do Hibernate.
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/api/kanban").header("Authorization", ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orcamento.projetoOs.codigo").value("OS-002"));
    }

    @Test
    void dadosDeOutraEtapaNaoSaoGravados() throws Exception {
        String ana = bearer("ana@empresa.com");
        int id = criarOrcamento(ana);

        // Ainda em "Orçamento": não há campos de Kanban para esta etapa.
        salvarDados(id, ana, "{\"numeroContrato\": \"CT-1\"}").andExpect(status().isBadRequest());
    }

    @Test
    void desfechoSincronizaOrcamentoEKanbanEProtegeOFluxoDaVenda() throws Exception {
        String ana = bearer("ana@empresa.com");
        String pedro = bearer("pedro@empresa.com");
        int id = criarOrcamento(ana);

        mockMvc.perform(get("/api/kanban/" + id).header("Authorization", pedro))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orcamento.desfecho").value("EM_NEGOCIACAO"));
        salvarDesfecho("/api/kanban", id, pedro, "{\"desfecho\": \"GANHO\"}")
                .andExpect(status().isForbidden());
        salvarDesfecho("/api/orcamentos", id, pedro, "{\"desfecho\": \"GANHO\"}")
                .andExpect(status().isForbidden());
        salvarDesfecho("/api/kanban", id, ana, "{\"desfecho\": \"PERDIDO\", \"motivoPerda\": \"  \"}")
                .andExpect(status().isBadRequest());
        salvarDesfecho("/api/orcamentos", id, ana, "{\"desfecho\": \"PERDIDO\", \"motivoPerda\": \"  Prazo incompatível  \"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motivoPerda").value("Prazo incompatível"));

        entityManager.flush();
        entityManager.clear();
        mockMvc.perform(get("/api/kanban/" + id).header("Authorization", pedro))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orcamento.desfecho").value("PERDIDO"))
                .andExpect(jsonPath("$.orcamento.motivoPerda").value("Prazo incompatível"))
                .andExpect(jsonPath("$.proximaEtapa").doesNotExist());
        avancar(id, ana).andExpect(status().isConflict());

        salvarDesfecho("/api/kanban", id, ana, "{\"desfecho\": \"EM_NEGOCIACAO\"}")
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/orcamentos").header("Authorization", ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].desfecho").value("EM_NEGOCIACAO"))
                .andExpect(jsonPath("$[0].motivoPerda").doesNotExist());

        salvarDesfecho("/api/kanban", id, ana, "{\"desfecho\": \"GANHO\"}")
                .andExpect(status().isOk());
        avancar(id, ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.orcamento.desfecho").value("GANHO"));
        salvarDesfecho("/api/orcamentos", id, ana, "{\"desfecho\": \"EM_NEGOCIACAO\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void compradorNaoUsaOKanban() throws Exception {
        mockMvc.perform(get("/api/kanban").header("Authorization", bearer("maria@empresa.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void listaAsEtapasNaOrdem() throws Exception {
        mockMvc.perform(get("/api/kanban/etapas").header("Authorization", bearer("ana@empresa.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].nome").value("Orçamento"))
                .andExpect(jsonPath("$[5].nome").value("Garantia"));
    }

    private int criarOrcamento(String token) throws Exception {
        String resposta = mockMvc.perform(post("/api/orcamentos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId": 1, "levantamentoTecnico": "Nova linha de envase",
                                 "materiaisPrevistos": [{"materialCatalogoId": 1, "quantidade": 30}],
                                 "prazoEstimadoDias": 45, "precoEstimado": 85000}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(resposta, "$.id");
    }

    private ResultActions avancar(int id, String token) throws Exception {
        return mockMvc.perform(post("/api/kanban/" + id + "/avancar").header("Authorization", token));
    }

    private ResultActions salvarDados(int id, String token, String json) throws Exception {
        return mockMvc.perform(put("/api/kanban/" + id + "/dados").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions salvarDesfecho(String rota, int id, String token, String json) throws Exception {
        return mockMvc.perform(put(rota + "/" + id + "/desfecho").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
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
