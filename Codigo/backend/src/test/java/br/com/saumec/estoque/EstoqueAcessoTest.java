package br.com.saumec.estoque;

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

// Usa os usuarios de teste do data.sql (senha 123123):
// admin = Administrador, maria = Comprador, carlos = Almoxarifado, joao = Funcionario.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EstoqueAcessoTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {"admin@empresa.com", "maria@empresa.com", "carlos@empresa.com"})
    void comprasAlmoxarifadoEAdministradorConsultamOEstoque(String email) throws Exception {
        mockMvc.perform(get("/api/estoque")
                        .header("Authorization", "Bearer " + fazerLogin(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens").isArray());
    }

    @Test
    void funcionarioRecebeAcessoNegado() throws Exception {
        mockMvc.perform(get("/api/estoque")
                        .header("Authorization", "Bearer " + fazerLogin("joao@empresa.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioSemLoginRecebeNaoAutorizado() throws Exception {
        mockMvc.perform(get("/api/estoque"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoRecebeNaoAutorizado() throws Exception {
        mockMvc.perform(get("/api/estoque")
                        .header("Authorization", "Bearer token-que-nao-existe"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void compradorNaoPodeRegistrarBaixa() throws Exception {
        mockMvc.perform(post("/api/estoque/baixas")
                        .header("Authorization", "Bearer " + fazerLogin("maria@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materialId\":1,\"quantidade\":1,\"projetoOsId\":1}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value(
                        "Apenas o Almoxarifado pode registrar baixas de material."));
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
