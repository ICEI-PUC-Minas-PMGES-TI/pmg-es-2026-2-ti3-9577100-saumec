package br.com.saumec.orcamento;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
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
class OrcamentoComercialTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void comercialRegistraOrcamentoEOCartaoFicaNaEtapaOrcamento() throws Exception {
        String token = bearer("ana@empresa.com");
        OrcamentoComercialRequest pedido = new OrcamentoComercialRequest(
                1L,
                "Construtora Horizonte",
                "12.345.678/0001-90",
                "contato@horizonte.example",
                "Reforma elétrica de galpão industrial.",
                java.util.List.of(new OrcamentoComercialRequest.MaterialPrevisto(1L, 25)),
                30,
                new java.math.BigDecimal("12500.00")
        );

        String resposta = mockMvc.perform(post("/api/orcamentos")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pedido)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etapa").value("Orçamento"))
                .andExpect(jsonPath("$.clienteNome").value("Cervejaria Serra Azul Ltda"))
                .andExpect(jsonPath("$.clienteDocumento").value("45.123.987/0001-55"))
                .andExpect(jsonPath("$.levantamentoTecnico").value("Reforma elétrica de galpão industrial."))
                .andExpect(jsonPath("$.materiaisPrevistos[0].materialCatalogo.nome")
                        .value("Cabo elétrico 10 mm²"))
                .andExpect(jsonPath("$.materiaisPrevistos[0].quantidade").value(25))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = JsonPath.read(resposta, "$.id");
        mockMvc.perform(get("/api/orcamentos").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].precoEstimado").value(12500.0));
    }

    @Test
    void orcamentoRecusaMaterialAusenteEUsuarioSemPerfilComercial() throws Exception {
        String pedidoSemMaterial = """
                {
                  "clienteId": 1,
                  "clienteNome": "Cliente",
                  "levantamentoTecnico": "Inspeção técnica",
                  "materiaisPrevistos": [],
                  "prazoEstimadoDias": 3,
                  "precoEstimado": 100
                }
                """;

        mockMvc.perform(post("/api/orcamentos")
                        .header("Authorization", bearer("ana@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pedidoSemMaterial))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());

        mockMvc.perform(get("/api/orcamentos")
                        .header("Authorization", bearer("maria@empresa.com")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").exists());
    }

    private String bearer(String email) throws Exception {
        String resposta = mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
