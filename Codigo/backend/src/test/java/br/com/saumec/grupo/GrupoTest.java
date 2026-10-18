package br.com.saumec.grupo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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
class GrupoTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void naoCriaGrupoSemNomeOuComNomeRepetido() throws Exception {
        String admin = bearer("admin@empresa.com");

        mockMvc.perform(post("/api/grupos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/grupos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\": \" comercial \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Já existe um grupo com o nome comercial."));
    }

    @Test
    void idEnviadoNoCorpoNaoRenomeiaGrupoExistente() throws Exception {
        String admin = bearer("admin@empresa.com");

        mockMvc.perform(post("/api/grupos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\": 1, \"nome\": \"Engenharia\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Engenharia"));

        mockMvc.perform(get("/api/grupos").header("Authorization", admin))
                .andExpect(jsonPath("$[?(@.id == 1)].nome").value("Funcionário"));
    }

    @Test
    void projetistaDoDataSqlUsaProjetosEKanbanMasNaoCadastraCliente() throws Exception {
        String pedro = bearer("pedro@empresa.com");

        mockMvc.perform(get("/api/projetos-os/1/prazos").header("Authorization", pedro))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/kanban").header("Authorization", pedro))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/clientes").header("Authorization", pedro))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/clientes").header("Authorization", pedro)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"X\", \"cpfCnpj\": \"52998224725\"}"))
                .andExpect(status().isForbidden());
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
