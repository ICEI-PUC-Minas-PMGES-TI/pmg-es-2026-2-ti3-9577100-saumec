package br.com.saumec.apontamentohoras;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApontamentoHorasTest {
    @Autowired MockMvc mvc;

    @Test
    void funcionarioRegistraEConsultaSomenteOsPropriosApontamentos() throws Exception {
        long projetoId = criarProjeto();
        String funcionario = bearer("joao@empresa.com");

        mvc.perform(post("/api/apontamentos-horas")
                        .header("Authorization", funcionario)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projetoOsId":%d,"data":"%s","horas":2.5,"atividade":"Montagem e revisão"}
                                """.formatted(projetoId, LocalDate.now())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.funcionario").value("João Silva"))
                .andExpect(jsonPath("$.codigoProjetoOs").value("PROJ-HORAS-TESTE"))
                .andExpect(jsonPath("$.horas").value(2.5));

        mvc.perform(get("/api/apontamentos-horas").header("Authorization", funcionario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].atividade").value("Montagem e revisão"))
                .andExpect(jsonPath("$[0].projetoOsId").value(projetoId));

        mvc.perform(get("/api/apontamentos-horas").header("Authorization", bearer("pedro@empresa.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void bloqueiaPerfilSemPermissaoERecusaDadosInvalidos() throws Exception {
        long projetoId = criarProjeto();
        String funcionario = bearer("joao@empresa.com");
        String corpo = """
                {"projetoOsId":%d,"data":"%s","horas":25,"atividade":"Atividade"}
                """.formatted(projetoId, LocalDate.now());

        mvc.perform(post("/api/apontamentos-horas")
                        .header("Authorization", bearer("maria@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/apontamentos-horas")
                        .header("Authorization", funcionario)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    private long criarProjeto() throws Exception {
        String resposta = mvc.perform(post("/api/projetos-os")
                        .header("Authorization", bearer("admin@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"codigo":"PROJ-HORAS-TESTE","nome":"Projeto para apontamento",
                                 "clienteNome":"Cliente Teste","tipo":"PROJETO","ativo":true}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");
        return id.longValue();
    }

    private String bearer(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
