package br.com.saumec.sobra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.saumec.estoque.MovimentacaoEstoqueRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// Sobras de material (Sprint 4, Ana): registro sem mexer no estoque e
// devolução que lança a quantidade no saldo uma única vez.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SobraTest {

    @Autowired MockMvc mvc;
    @Autowired SobraService service;
    @Autowired MovimentacaoEstoqueRepository movimentacoes;
    @Autowired SobraMaterialRepository sobras;

    @Test
    void registrarNaoAlteraOEstoqueEDevolverSoma() throws Exception {
        long saldoAntes = saldo(1L);

        String resposta = mvc.perform(post("/api/sobras")
                        .header("Authorization", token("carlos@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materialId\":1,\"projetoOsId\":1,\"quantidade\":7,\"observacao\":\"Prateleira B\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.devolvida").value(false))
                .andExpect(jsonPath("$.material.id").value(1))
                .andExpect(jsonPath("$.projetoOs.id").value(1))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        assertThat(saldo(1L)).isEqualTo(saldoAntes);

        mvc.perform(post("/api/sobras/" + id + "/devolver").header("Authorization", token("carlos@empresa.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devolvida").value(true));

        assertThat(saldo(1L)).isEqualTo(saldoAntes + 7);

        // Devolver de novo não pode somar outra vez.
        mvc.perform(post("/api/sobras/" + id + "/devolver").header("Authorization", token("carlos@empresa.com")))
                .andExpect(status().isConflict());
        assertThat(saldo(1L)).isEqualTo(saldoAntes + 7);
    }

    @Test
    void validaQuantidadeEDadosObrigatorios() {
        assertThatThrownBy(() -> service.registrar(new SobraService.SobraRequest(1L, 1L, 0, null), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.registrar(new SobraService.SobraRequest(null, 1L, 3, null), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.registrar(new SobraService.SobraRequest(1L, null, 3, null), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sobraDisponivelEntraNaSomaDoAlertaAteSerDevolvida() {
        var sobra = service.registrar(new SobraService.SobraRequest(1L, 1L, 4, null), null);
        assertThat(disponivel(1L)).isEqualTo(4);

        service.devolver(sobra.getId());
        assertThat(disponivel(1L)).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"carlos@empresa.com", "admin@empresa.com"})
    void almoxarifadoEAdministradorAcessam(String email) throws Exception {
        mvc.perform(get("/api/sobras").header("Authorization", token(email)))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao@empresa.com", "maria@empresa.com", "rafael@empresa.com"})
    void outrosPerfisNaoAcessam(String email) throws Exception {
        mvc.perform(get("/api/sobras").header("Authorization", token(email)))
                .andExpect(status().isForbidden());
    }

    private long saldo(Long materialId) {
        return movimentacoes.calcularSaldos().stream()
                .filter(s -> materialId.equals(s.getMaterialId()))
                .mapToLong(s -> s.getSaldo() == null ? 0 : s.getSaldo())
                .sum();
    }

    private long disponivel(Long materialId) {
        return sobras.somarSobrasDisponiveis().stream()
                .filter(s -> materialId.equals(s.getMaterialId()))
                .mapToLong(s -> s.getQuantidade() == null ? 0 : s.getQuantidade())
                .sum();
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
