package br.com.saumec.cliente;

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

// T1 — Clientes (RF05). Usuários do data.sql: ana = Comercial, maria = Comprador.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClienteTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void comercialCadastraClienteComDocumentoFormatado() throws Exception {
        String ana = bearer("ana@empresa.com");

        String resposta = mockMvc.perform(post("/api/clientes").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "  Envasadora Minas  ", "cpfCnpj": "11222333000181",
                                 "contato": "Joana", "email": "joana@envasadora.example"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Envasadora Minas"))
                .andExpect(jsonPath("$.cpfCnpj").value("11.222.333/0001-81"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andReturn().getResponse().getContentAsString();

        int id = JsonPath.read(resposta, "$.id");

        mockMvc.perform(put("/api/clientes/" + id).header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Envasadora Minas\", \"cpfCnpj\": \"98765432100\", \"ativo\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpfCnpj").value("987.654.321-00"))
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void recusaDocumentoRepetidoOuInvalido() throws Exception {
        String ana = bearer("ana@empresa.com");

        // Mesmo CNPJ do cliente 1 do data.sql, digitado sem máscara.
        mockMvc.perform(post("/api/clientes").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Outro\", \"cpfCnpj\": \"45123987000155\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Já existe um cliente cadastrado com este CPF/CNPJ."));

        mockMvc.perform(post("/api/clientes").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Outro\", \"cpfCnpj\": \"123\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/clientes").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Outro\", \"cpfCnpj\": \"11222333000181\", \"email\": \"sem-arroba\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Informe um e-mail válido."));
    }

    @Test
    void clienteComProjetoNaoPodeSerExcluido() throws Exception {
        mockMvc.perform(delete("/api/clientes/1").header("Authorization", bearer("ana@empresa.com")))
                .andExpect(status().isConflict());
    }

    @Test
    void compradorNaoAcessaClientes() throws Exception {
        mockMvc.perform(get("/api/clientes").header("Authorization", bearer("maria@empresa.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void orcamentoRecusaClienteInativo() throws Exception {
        String ana = bearer("ana@empresa.com");

        mockMvc.perform(put("/api/clientes/2").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Bebidas Vale Verde S.A.\", \"cpfCnpj\": \"67890123000144\", \"ativo\": false}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/orcamentos").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId": 2, "levantamentoTecnico": "Troca de esteira",
                                 "materiaisPrevistos": [{"materialCatalogoId": 1, "quantidade": 2}],
                                 "prazoEstimadoDias": 10, "precoEstimado": 1000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("O cliente Bebidas Vale Verde S.A. está inativo."));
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
