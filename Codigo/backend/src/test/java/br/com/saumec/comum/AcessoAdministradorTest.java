package br.com.saumec.comum;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// O Administrador acessa todas as partes da API; os outros perfis continuam limitados.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AcessoAdministradorTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/solicitacoes",
            "/api/materiais",
            "/api/compras/orcamentos-aprovados",
            "/api/fornecedores",
            "/api/recebimentos/pendentes",
            "/api/estoque",
            "/api/usuarios"
    })
    void administradorAcessaTodasAsPartes(String caminho) throws Exception {
        mockMvc.perform(get(caminho)
                        .header("Authorization", "Bearer " + fazerLogin("admin@empresa.com")))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/compras/orcamentos-aprovados",
            "/api/fornecedores",
            "/api/recebimentos/pendentes",
            "/api/estoque",
            "/api/usuarios"
    })
    void funcionarioContinuaBloqueado(String caminho) throws Exception {
        mockMvc.perform(get(caminho)
                        .header("Authorization", "Bearer " + fazerLogin("joao@empresa.com")))
                .andExpect(status().isForbidden());
    }

    private String fazerLogin(String email) throws Exception {
        String resposta = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(resposta, "$.token");
    }

}
