package br.com.saumec.solicitacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.com.saumec.projeto.ProjetoOsRepository;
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
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SolicitacaoCompraTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired SolicitacaoRepository solicitacoes;
    @Autowired ProjetoOsRepository projetos;

    @Test
    void criaPedidoVinculadoAoProjetoComPrazoEIgnoraNomeForjado() throws Exception {
        String token = token();
        Map<String, Object> dados = pedido();
        dados.put("setorProjeto", "Destino forjado");
        String resposta = mvc.perform(post("/api/solicitacoes").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(dados)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.projetoOs.id").value(1))
            .andExpect(jsonPath("$.setorProjeto").value("PROJ-001 — Reforma Galpão A"))
            .andExpect(jsonPath("$.dataNecessidade").value(LocalDate.now().toString()))
            .andExpect(jsonPath("$.status").value("Pendente"))
            .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");
        mvc.perform(get("/api/solicitacoes/" + id).header("Authorization", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.projetoOs.codigo").value("PROJ-001"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"materialCatalogo", "projetoOs", "quantidade", "prioridade", "dataNecessidade", "justificativa"})
    void rejeitaCadaCampoObrigatorioAusenteSemGravar(String campo) throws Exception {
        Map<String, Object> dados = pedido();
        dados.remove(campo);
        rejeitar(dados);
    }

    @Test
    void rejeitaProjetoInexistenteInativoOuSemId() throws Exception {
        Map<String, Object> dados = pedido();
        dados.put("projetoOs", Map.of("id", 99999));
        rejeitar(dados);
        dados.put("projetoOs", Map.of());
        rejeitar(dados);
        var projeto = projetos.findById(1L).orElseThrow();
        projeto.setAtivo(false);
        projetos.saveAndFlush(projeto);
        rejeitar(pedido());
    }

    @Test
    void rejeitaPrazoPassadoQuantidadeInvalidaEPrioridadeOuJustificativaVazias() throws Exception {
        Map<String, Object> dados = pedido();
        dados.put("dataNecessidade", LocalDate.now().minusDays(1).toString());
        rejeitar(dados);
        dados = pedido();
        dados.put("quantidade", 0);
        rejeitar(dados);
        dados = pedido();
        dados.put("prioridade", "Urgente inventada");
        rejeitar(dados);
        dados = pedido();
        dados.put("justificativa", "   ");
        rejeitar(dados);
    }

    private Map<String, Object> pedido() {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("materialCatalogo", Map.of("id", 5));
        dados.put("projetoOs", Map.of("id", 1));
        dados.put("quantidade", 2);
        dados.put("prioridade", "Alta");
        dados.put("dataNecessidade", LocalDate.now().toString());
        dados.put("justificativa", "Material para execução do projeto");
        return dados;
    }
    private void rejeitar(Map<String, Object> dados) throws Exception {
        long antes = solicitacoes.count();
        mvc.perform(post("/api/solicitacoes").header("Authorization", token())
            .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(dados)))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erro").isNotEmpty());
        assertThat(solicitacoes.count()).isEqualTo(antes);
    }
    private String token() throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"joao@empresa.com\",\"senha\":\"123123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
