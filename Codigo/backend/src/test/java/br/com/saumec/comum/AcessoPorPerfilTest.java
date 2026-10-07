package br.com.saumec.comum;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

// Falhas B01, B02, B07, B08 e B09 do plano de reparos.
// Usuarios do data.sql (senha 123123): admin, maria = Comprador, carlos = Almoxarifado, joao = Funcionario.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AcessoPorPerfilTest {

    private static final String NOVO_USUARIO = """
            {"nome": "Pessoa Nova", "email": "nova@empresa.com", "senha": "segredo1", "grupo": {"id": 3}}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void cadastroDeUsuarioSemLoginRecebeNaoAutorizado() throws Exception {
        mockMvc.perform(post("/api/usuarios/cadastro").contentType(MediaType.APPLICATION_JSON).content(NOVO_USUARIO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void soOAdministradorCadastraUsuario() throws Exception {
        mockMvc.perform(post("/api/usuarios/cadastro").header("Authorization", bearer("joao@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON).content(NOVO_USUARIO))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/usuarios/cadastro").header("Authorization", bearer("admin@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON).content(NOVO_USUARIO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grupo.nome").value("Administrador"));
    }

    @Test
    void funcionarioNaoCotaNemMudaStatus() throws Exception {
        String joao = bearer("joao@empresa.com");

        mockMvc.perform(post("/api/solicitacoes/23/cotacoes").header("Authorization", joao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fornecedor\": {\"id\": 1}, \"valorUnitario\": 1, \"prazoEntrega\": 1, \"condicaoPagamento\": \"À vista\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/solicitacoes/23/status").header("Authorization", joao)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"Em análise\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void funcionarioConsultaMasNaoAlteraOCatalogo() throws Exception {
        String joao = bearer("joao@empresa.com");

        mockMvc.perform(get("/api/materiais").header("Authorization", joao))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/materiais").header("Authorization", joao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"X\", \"descricao\": \"X\", \"unidadeMedida\": \"unidades\", \"categoria\": \"Outro\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void funcionarioSoAbreAsPropriasSolicitacoes() throws Exception {
        String joao = bearer("joao@empresa.com");

        // #23 e do Joao; #19 e do Carlos.
        mockMvc.perform(get("/api/solicitacoes/23").header("Authorization", joao))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/solicitacoes/19").header("Authorization", joao))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void cadaLoginGeraUmTokenNovoESairInvalidaOToken() throws Exception {
        String primeiro = token("maria@empresa.com");
        String segundo = token("maria@empresa.com");

        assertThat(segundo).isNotEqualTo(primeiro);

        mockMvc.perform(get("/api/solicitacoes").header("Authorization", "Bearer " + primeiro))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/usuarios/logout").header("Authorization", "Bearer " + segundo))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/solicitacoes").header("Authorization", "Bearer " + segundo))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void senhaCurtaEhRecusadaESoSeTrocaAPropriaSenha() throws Exception {
        String joao = bearer("joao@empresa.com");

        mockMvc.perform(put("/api/usuarios/2/senha").header("Authorization", joao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\": \"123123\", \"novaSenha\": \"\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/usuarios/2/senha").header("Authorization", joao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\": \"errada1\", \"novaSenha\": \"novasenha\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/usuarios/3/senha").header("Authorization", joao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\": \"123123\", \"novaSenha\": \"novasenha\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void naoDesativaOUnicoAdministrador() throws Exception {
        mockMvc.perform(put("/api/usuarios/1/ativo").header("Authorization", bearer("admin@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}"))
                .andExpect(status().isConflict());
    }

    @Test
    void naoExcluiMaterialComMovimentacao() throws Exception {
        // Cimento CP-II (2) tem movimentacoes no data.sql.
        mockMvc.perform(delete("/api/materiais/2").header("Authorization", bearer("admin@empresa.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").exists());
    }

    private String bearer(String email) throws Exception {
        return "Bearer " + token(email);
    }

    private String token(String email) throws Exception {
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
