package br.com.saumec.projeto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProjetoOsTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired ProjetoOsRepository repository;

    @Test
    void cadastraProjetoDoClienteEOsRelacionada() throws Exception {
        long projeto = criar(projeto("PROJ-TESTE"));
        Map<String, Object> os = os("OS-TESTE", projeto);
        os.put("clienteNome", "Cliente forjado");
        String resposta = enviar(post("/api/projetos-os"), os).andExpect(status().isOk())
            .andExpect(jsonPath("$.tipo").value("OS"))
            .andExpect(jsonPath("$.clienteNome").value("Cliente Teste"))
            .andExpect(jsonPath("$.projetoPai.id").value(projeto))
            .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");
        mvc.perform(get("/api/projetos-os/" + id).header("Authorization", token("admin@empresa.com")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.projetoPai.codigo").value("PROJ-TESTE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"codigo", "nome", "clienteNome"})
    void exigeDadosObrigatoriosDoProjeto(String campo) throws Exception {
        Map<String, Object> dados = projeto("PROJ-VAZIO");
        dados.put(campo, "   ");
        long antes = repository.count();
        enviar(post("/api/projetos-os"), dados).andExpect(status().isBadRequest());
        assertThat(repository.count()).isEqualTo(antes);
    }

    @Test
    void exigeProjetoValidoParaOs() throws Exception {
        Map<String, Object> dados = os("OS-SEM-PAI", 99999);
        enviar(post("/api/projetos-os"), dados).andExpect(status().isBadRequest());
        dados.remove("projetoPaiId");
        enviar(post("/api/projetos-os"), dados).andExpect(status().isBadRequest());
        enviar(post("/api/projetos-os"), os("OS-DE-OS", 2)).andExpect(status().isBadRequest());
    }

    @Test
    void rejeitaCodigoDuplicadoSemDistinguirMaiusculas() throws Exception {
        criar(projeto("PROJ-UNICO"));
        enviar(post("/api/projetos-os"), projeto(" proj-unico ")).andExpect(status().isConflict());
    }

    @Test
    void editaProjetoEAtualizaClienteDasOs() throws Exception {
        long id = criar(projeto("PROJ-EDITAR"));
        long osId = criar(os("OS-EDITAR", id));
        Map<String, Object> dados = projeto("PROJ-EDITAR");
        dados.put("clienteNome", "Cliente atualizado");
        dados.put("nome", "Projeto atualizado");
        enviar(put("/api/projetos-os/" + id), dados).andExpect(status().isOk());
        mvc.perform(get("/api/projetos-os/" + osId).header("Authorization", token("admin@empresa.com")))
            .andExpect(jsonPath("$.clienteNome").value("Cliente atualizado"))
            .andExpect(jsonPath("$.projetoPai.nome").value("Projeto atualizado"));
    }

    @Test
    void inativaOsAntesDoProjetoEMantemHistorico() throws Exception {
        long id = criar(projeto("PROJ-INATIVAR"));
        long osId = criar(os("OS-INATIVAR", id));
        Map<String, Object> projeto = projeto("PROJ-INATIVAR");
        projeto.put("ativo", false);
        enviar(put("/api/projetos-os/" + id), projeto).andExpect(status().isConflict());
        Map<String, Object> os = os("OS-INATIVAR", id);
        os.put("ativo", false);
        enviar(put("/api/projetos-os/" + osId), os).andExpect(status().isOk());
        enviar(put("/api/projetos-os/" + id), projeto).andExpect(status().isOk());
        enviar(post("/api/projetos-os"), os("OS-PAI-INATIVO", id)).andExpect(status().isBadRequest());
        assertThat(repository.findById(osId)).isPresent();
    }

    @Test
    void impedeMudarTipoOuTransferirOsParaOutroProjeto() throws Exception {
        long id = criar(projeto("PROJ-FIXO"));
        long osId = criar(os("OS-FIXA", id));
        enviar(put("/api/projetos-os/" + osId), os("OS-FIXA", 1)).andExpect(status().isBadRequest());
        enviar(put("/api/projetos-os/" + id), os("PROJ-FIXO", 1)).andExpect(status().isBadRequest());
    }

    @Test
    void validaDatasETamanhoDosCampos() throws Exception {
        Map<String, Object> dados = projeto("PROJ-DATAS");
        dados.put("dataInicio", "2026-10-20");
        dados.put("prazoEntrega", "2026-10-19");
        enviar(post("/api/projetos-os"), dados).andExpect(status().isBadRequest());
        dados = projeto("PROJ-LONGO");
        dados.put("nome", "x".repeat(151));
        enviar(post("/api/projetos-os"), dados).andExpect(status().isBadRequest());
    }

    @Test
    void novoProjetoEOsAlimentamSolicitacaoEPrazos() throws Exception {
        long id = criar(projeto("PROJ-INTEGRADO"));
        long osId = criar(os("OS-INTEGRADA", id));
        mvc.perform(put("/api/projetos-os/" + id + "/prazos").header("Authorization", token("admin@empresa.com"))
            .contentType(MediaType.APPLICATION_JSON).content("""
                [{"setor":"Engenharia","prazo":"%s"}]
                """.formatted(LocalDate.now().plusDays(5))))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].projetoOs.id").value(id));
        for (long destino : new long[] { id, osId }) {
            mvc.perform(post("/api/solicitacoes").header("Authorization", token("joao@empresa.com"))
                .contentType(MediaType.APPLICATION_JSON).content("""
                    {"materialCatalogo":{"id":5},"projetoOs":{"id":%d},"quantidade":2,
                     "prioridade":"Alta","dataNecessidade":"%s","justificativa":"Execução"}
                    """.formatted(destino, LocalDate.now().plusDays(3))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.projetoOs.id").value(destino));
        }
    }

    @Test
    void protegeAlteracoesEPermiteConsultaAutenticada() throws Exception {
        mvc.perform(get("/api/projetos-os")).andExpect(status().isUnauthorized());
        String funcionario = token("joao@empresa.com");
        mvc.perform(get("/api/projetos-os").header("Authorization", funcionario)).andExpect(status().isOk());
        mvc.perform(post("/api/projetos-os").header("Authorization", funcionario)
            .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(projeto("PROJ-NEGADO"))))
            .andExpect(status().isForbidden());
        enviar(put("/api/projetos-os/99999"), projeto("PROJ-AUSENTE")).andExpect(status().isNotFound());
    }

    private Map<String, Object> projeto(String codigo) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("tipo", "PROJETO"); dados.put("codigo", codigo); dados.put("nome", "Projeto de teste");
        dados.put("clienteNome", "Cliente Teste"); dados.put("ativo", true);
        return dados;
    }
    private Map<String, Object> os(String codigo, long projeto) {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("tipo", "OS"); dados.put("codigo", codigo); dados.put("nome", "Serviço de teste");
        dados.put("projetoPaiId", projeto); dados.put("ativo", true);
        return dados;
    }
    private long criar(Map<String, Object> dados) throws Exception {
        String resposta = enviar(post("/api/projetos-os"), dados).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id"); return id.longValue();
    }
    private ResultActions enviar(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
            Map<String, Object> dados) throws Exception {
        return mvc.perform(request.header("Authorization", token("admin@empresa.com"))
            .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(dados)));
    }
    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
