package br.com.saumec.prazo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class PrazoInternoTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PrazoInternoRepository repository;

    @Test
    void gravaRecuperaEditaERemoveSetoresSemAfetarOutroProjeto()
            throws Exception {

        String token = token("admin@empresa.com");

        salvar(token, 1, """
                [
                    {"setor":"Engenharia","prazo":"%s"},
                    {"setor":"Compras","prazo":"%s"}
                ]
                """.formatted(
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(3)), 200);

        salvar(token, 2, """
                [{"setor":"Compras","prazo":"%s"}]
                """.formatted(LocalDate.now().plusDays(5)), 200);

        mvc.perform(get("/api/projetos-os/1/prazos")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        salvar(token, 1, """
                [{"setor":"Compras","prazo":"%s"}]
                """.formatted(LocalDate.now().plusDays(10)), 200);

        assertThat(repository.findByProjetoOsIdOrderBySetorAsc(1L))
                .hasSize(1);

        assertThat(repository.findByProjetoOsIdOrderBySetorAsc(1L)
                .get(0).getPrazo())
                .isEqualTo(LocalDate.now().plusDays(10));

        assertThat(repository.findByProjetoOsIdOrderBySetorAsc(2L)
                .get(0).getPrazo())
                .isEqualTo(LocalDate.now().plusDays(5));
    }

    @Test
    void rejeitaDadosIncompletosDuplicadosEPassados() throws Exception {
        String token = token("admin@empresa.com");

        salvar(token, 1, "[]", 400);

        salvar(token, 1, """
                [{"setor":" "}]
                """, 400);

        salvar(token, 1, """
                [{"setor":"Compras"}]
                """, 400);

        salvar(token, 1, """
                [{"setor":"Compras","prazo":"%s"}]
                """.formatted(LocalDate.now().minusDays(1)), 400);

        salvar(token, 1, """
                [
                    {"setor":"Compras","prazo":"%s"},
                    {"setor":" compras ","prazo":"%s"}
                ]
                """.formatted(LocalDate.now(), LocalDate.now()), 400);

        assertThat(repository.findByProjetoOsIdOrderBySetorAsc(1L))
                .isEmpty();

        salvar(token, 99999, "[]", 404);
    }

    @Test
    void exigeLoginEPerfilAdequado() throws Exception {
        mvc.perform(get("/api/projetos-os"))
                .andExpect(status().isUnauthorized());

        String funcionario = token("joao@empresa.com");

        mvc.perform(get("/api/projetos-os")
                        .header("Authorization", funcionario))
                .andExpect(status().isOk());

        mvc.perform(get("/api/projetos-os/1/prazos")
                        .header("Authorization", funcionario))
                .andExpect(status().isForbidden());

        salvar(funcionario, 1, "[]", 403);
    }

    @Test
    void falhaDeValidacaoPreservaConjuntoAnterior() throws Exception {
        String token = token("admin@empresa.com");

        salvar(token, 1, """
                [{"setor":"Compras","prazo":"%s"}]
                """.formatted(LocalDate.now().plusDays(3)), 200);

        salvar(token, 1, """
                [
                    {"setor":"Compras","prazo":"%s"},
                    {"setor":"Produção"}
                ]
                """.formatted(LocalDate.now().plusDays(8)), 400);

        mvc.perform(get("/api/projetos-os/1/prazos")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].prazo")
                        .value(LocalDate.now().plusDays(3).toString()));
    }

    private void salvar(
            String token,
            long projeto,
            String json,
            int esperado) throws Exception {

        mvc.perform(put("/api/projetos-os/" + projeto + "/prazos")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is(esperado));
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","senha":"123123"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}