package br.com.saumec.historico;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.usuario.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// RF12 e RF43 (T5): histórico de alterações. As alterações são feitas pela
// API, para o responsável sair do usuário logado; cada teste usa um nome
// próprio na pesquisa, para não depender de outros registros.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HistoricoTest {

    @Autowired MockMvc mvc;
    @Autowired SolicitacaoRepository solicitacoes;
    @Autowired MaterialCatalogoRepository materiais;
    @Autowired UsuarioRepository usuarios;

    @Test
    void mudarStatusDaSolicitacaoGeraLinhaComOResponsavel() throws Exception {
        var solicitacao = solicitacao("Cabo elétrico RF43-STATUS");

        mvc.perform(put("/api/solicitacoes/" + solicitacao.getId() + "/status")
                        .header("Authorization", token("maria@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Em análise\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/historico").param("pesquisa", "RF43-STATUS")
                        .header("Authorization", token("rafael@empresa.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.registros[0].tipoEntidade").value("SOLICITACAO"))
                .andExpect(jsonPath("$.registros[0].acaoCodigo").value("EDICAO"))
                .andExpect(jsonPath("$.registros[0].registro")
                        .value(String.format("#%03d — Cabo elétrico RF43-STATUS", solicitacao.getId())))
                .andExpect(jsonPath("$.registros[0].descricao").value("Status: Pendente → Em análise"))
                .andExpect(jsonPath("$.registros[0].responsavel").value("Maria Souza"))
                .andExpect(jsonPath("$.responsaveis[?(@.nome == 'Maria Souza')]").isNotEmpty());

        Long maria = usuarios.findByEmail("maria@empresa.com").orElseThrow().getId();
        Long carlos = usuarios.findByEmail("carlos@empresa.com").orElseThrow().getId();
        String gestor = token("rafael@empresa.com");

        mvc.perform(get("/api/historico").param("pesquisa", "RF43-STATUS")
                        .param("responsavelId", String.valueOf(maria)).header("Authorization", gestor))
                .andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/historico").param("pesquisa", "RF43-STATUS")
                        .param("responsavelId", String.valueOf(carlos)).header("Authorization", gestor))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void fluxoDeCompraRegistraCadaPasso() throws Exception {
        String joao = token("joao@empresa.com");
        String maria = token("maria@empresa.com");

        String criada = mvc.perform(post("/api/solicitacoes").header("Authorization", joao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"materialCatalogo": {"id": 5}, "projetoOs": {"id": 1}, "quantidade": 10,
                                 "prioridade": "Alta", "dataNecessidade": "%s", "justificativa": "Teste do histórico"}
                                """.formatted(LocalDate.now().plusDays(10))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(criada, "$.id");

        String proposta = mvc.perform(post("/api/solicitacoes/" + id + "/cotacoes").header("Authorization", maria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fornecedor": {"id": 1}, "valorUnitario": 3.50, "prazoEntrega": 4, "condicaoPagamento": "30 dias"}
                                """))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int idProposta = JsonPath.read(proposta, "$.id");

        mvc.perform(post("/api/solicitacoes/" + id + "/cotacoes/" + idProposta + "/aprovar")
                        .header("Authorization", maria))
                .andExpect(status().isOk());

        mvc.perform(post("/api/compras").header("Authorization", maria)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dataPedido": "%s", "valorUnitarioFinal": 3.50, "previsaoEntrega": "%s", "solicitacao": {"id": %d}}
                                """.formatted(LocalDate.now(), LocalDate.now().plusDays(4), id)))
                .andExpect(status().isOk());

        String admin = token("admin@empresa.com");
        String registro = String.format("#%03d — Cabo elétrico 2,5 mm²", id);

        // Mais recente primeiro: compra realizada, aprovação, proposta e criação.
        mvc.perform(get("/api/historico").param("tipo", "SOLICITACAO").param("pesquisa", registro)
                        .header("Authorization", admin))
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.registros[0].descricao").value("Status: Aprovado → Compra realizada"))
                .andExpect(jsonPath("$.registros[1].descricao").value(containsString("Status: Cotado → Aprovado")))
                .andExpect(jsonPath("$.registros[2].descricao").value(containsString("Status: Pendente → Cotado")))
                .andExpect(jsonPath("$.registros[3].acaoCodigo").value("CRIACAO"))
                .andExpect(jsonPath("$.registros[3].responsavel").value("João Silva"));

        mvc.perform(get("/api/historico").param("tipo", "COMPRA")
                        .param("pesquisa", String.format("solicitação #%03d,", id))
                        .header("Authorization", admin))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.registros[0].acaoCodigo").value("CRIACAO"))
                .andExpect(jsonPath("$.registros[0].registro").value(containsString("PC-")))
                .andExpect(jsonPath("$.registros[0].descricao").value(containsString("R$ 35,00")))
                .andExpect(jsonPath("$.registros[0].responsavel").value("Maria Souza"));
    }

    @Test
    void avancarCardDoKanbanRegistraMudancaDeEtapa() throws Exception {
        String ana = token("ana@empresa.com");
        String resposta = mvc.perform(post("/api/orcamentos").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId": 1, "levantamentoTecnico": "Teste do histórico",
                                 "materiaisPrevistos": [{"materialCatalogoId": 1, "quantidade": 30}],
                                 "prazoEstimadoDias": 45, "precoEstimado": 85000}
                                """))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(resposta, "$.id");

        mvc.perform(put("/api/orcamentos/" + id + "/desfecho").header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"desfecho\": \"GANHO\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/kanban/" + id + "/avancar").header("Authorization", ana))
                .andExpect(status().isOk());

        mvc.perform(get("/api/historico").param("tipo", "ETAPA_KANBAN").param("acao", "MUDANCA_ETAPA")
                        .param("pesquisa", String.format("#%03d —", id))
                        .header("Authorization", token("rafael@empresa.com")))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.registros[0].tipo").value("Etapa do Kanban"))
                .andExpect(jsonPath("$.registros[0].descricao").value("Etapa: Orçamento → Venda"))
                .andExpect(jsonPath("$.registros[0].responsavel").value("Ana Costa"));
    }

    @Test
    void editarMaterialDescreveOQueMudou() throws Exception {
        var material = material("Fita isolante RF43-EDICAO", "m");

        mvc.perform(put("/api/materiais/" + material.getId())
                        .header("Authorization", token("carlos@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Fita isolante RF43-EDICAO","descricao":"Material de teste",
                                 "unidadeMedida":"rolo","categoria":"Elétrica","ativo":true}
                                """))
                .andExpect(status().isOk());

        mvc.perform(get("/api/historico").param("pesquisa", "RF43-EDICAO")
                        .header("Authorization", token("admin@empresa.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.registros[0].tipoEntidade").value("MATERIAL"))
                .andExpect(jsonPath("$.registros[0].acaoCodigo").value("EDICAO"))
                .andExpect(jsonPath("$.registros[0].descricao").value("Unidade: m → rolo"))
                .andExpect(jsonPath("$.registros[0].responsavel").value("Carlos Lima"));
    }

    @Test
    void cadastrarEExcluirMaterialFicamNoHistorico() throws Exception {
        String admin = token("admin@empresa.com");

        String resposta = mvc.perform(post("/api/materiais").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Disjuntor RF43-EXCLUSAO","descricao":"Disjuntor de teste",
                                 "unidadeMedida":"un","categoria":"Elétrica","ativo":true}
                                """))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        mvc.perform(delete("/api/materiais/" + id).header("Authorization", admin))
                .andExpect(status().is2xxSuccessful());

        // A linha da exclusão continua com o nome, mesmo sem o material no banco.
        mvc.perform(get("/api/historico").param("pesquisa", "RF43-EXCLUSAO").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.registros[0].acaoCodigo").value("EXCLUSAO"))
                .andExpect(jsonPath("$.registros[0].registro").value(containsString("Disjuntor RF43-EXCLUSAO")))
                .andExpect(jsonPath("$.registros[1].acaoCodigo").value("CRIACAO"));
    }

    @Test
    void filtraPorTipoAcaoEPesquisaSemAcento() throws Exception {
        var material = material("Eletroduto RF43-FILTRO", "m");
        var solicitacao = solicitacao("Eletroduto RF43-FILTRO");
        String gestor = token("rafael@empresa.com");

        mvc.perform(put("/api/materiais/" + material.getId())
                        .header("Authorization", token("carlos@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Eletroduto RF43-FILTRO","descricao":"Descrição nova",
                                 "unidadeMedida":"m","categoria":"Elétrica","ativo":true}
                                """))
                .andExpect(status().isOk());
        mvc.perform(put("/api/solicitacoes/" + solicitacao.getId() + "/status")
                        .header("Authorization", token("maria@empresa.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"Cancelado\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/historico").param("pesquisa", "rf43-filtro").header("Authorization", gestor))
                .andExpect(jsonPath("$.total").value(2));

        mvc.perform(get("/api/historico").param("pesquisa", "rf43-filtro").param("tipo", "MATERIAL")
                        .header("Authorization", gestor))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.registros[0].tipo").value("Material"));

        mvc.perform(get("/api/historico").param("pesquisa", "rf43-filtro").param("acao", "EXCLUSAO")
                        .header("Authorization", gestor))
                .andExpect(jsonPath("$.total").value(0));

        // "descricao nova" sem acento encontra "Descrição nova" no que mudou.
        mvc.perform(get("/api/historico").param("pesquisa", "descricao nova").param("tipo", "MATERIAL")
                        .header("Authorization", gestor))
                .andExpect(jsonPath("$.registros[0].registro").value(containsString("RF43-FILTRO")))
                .andExpect(jsonPath("$.registros[0].descricao")
                        .value("Descrição: Material de teste → Descrição nova"));

        String hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo")).toString();
        mvc.perform(get("/api/historico").param("pesquisa", "rf43-filtro")
                        .param("dataInicial", hoje).param("dataFinal", hoje)
                        .header("Authorization", gestor))
                .andExpect(jsonPath("$.total").value(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "dataInicial=2026-11-02&dataFinal=2026-11-01", "dataInicial=abc", "tipo=OUTRO", "acao=OUTRA"})
    void rejeitaFiltrosInvalidos(String query) throws Exception {
        mvc.perform(get("/api/historico?" + query).header("Authorization", token("rafael@empresa.com")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void gestorEAdministradorConsultam() throws Exception {
        mvc.perform(get("/api/historico")).andExpect(status().isUnauthorized());
        for (String email : new String[] {"rafael@empresa.com", "admin@empresa.com"}) {
            mvc.perform(get("/api/historico").header("Authorization", token(email)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.registros").isArray());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao@empresa.com", "maria@empresa.com", "carlos@empresa.com"})
    void outrosPerfisNaoAcessam(String email) throws Exception {
        mvc.perform(get("/api/historico").header("Authorization", token(email)))
                .andExpect(status().isForbidden());
    }

    private MaterialCatalogo material(String nome, String unidade) {
        var material = new MaterialCatalogo();
        material.setNome(nome);
        material.setDescricao("Material de teste");
        material.setUnidadeMedida(unidade);
        material.setCategoria("Elétrica");
        material.setAtivo(true);
        return materiais.save(material);
    }

    private Solicitacao solicitacao(String material) {
        var solicitacao = new Solicitacao();
        solicitacao.setMaterial(material);
        solicitacao.setQuantidade(1);
        solicitacao.setStatus("Pendente");
        solicitacao.setDataSolicitacao(LocalDate.now());
        solicitacao.setSolicitante(usuarios.findByEmail("joao@empresa.com").orElseThrow());
        return solicitacoes.save(solicitacao);
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
