package br.com.saumec.consumo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.saumec.apontamentohoras.ApontamentoHoras;
import br.com.saumec.apontamentohoras.ApontamentoHorasRepository;
import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.consumo.ConsumoProjetoService.ItemConsumo;
import br.com.saumec.estoque.MovimentacaoEstoque;
import br.com.saumec.estoque.MovimentacaoEstoqueRepository;
import br.com.saumec.listamateriais.ItemListaMateriais;
import br.com.saumec.listamateriais.ItemListaMateriaisRepository;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.orcamento.OrcamentoComercial;
import br.com.saumec.orcamento.OrcamentoComercialRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.projeto.TipoProjetoOs;
import br.com.saumec.sobra.SobraMaterial;
import br.com.saumec.sobra.SobraMaterialRepository;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.usuario.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;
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
class ConsumoProjetoTest {

    @Autowired MockMvc mvc;
    @Autowired ConsumoProjetoService service;
    @Autowired ProjetoOsRepository projetos;
    @Autowired MaterialCatalogoRepository materiais;
    @Autowired ItemListaMateriaisRepository lista;
    @Autowired MovimentacaoEstoqueRepository movimentacoes;
    @Autowired SobraMaterialRepository sobras;
    @Autowired ApontamentoHorasRepository apontamentos;
    @Autowired OrcamentoComercialRepository cards;
    @Autowired CompraRepository compras;
    @Autowired SolicitacaoRepository solicitacoes;
    @Autowired UsuarioRepository usuarios;

    // ---------- T3: consumo por projeto ----------

    @Test
    void comparaPrevistoComBaixadoMenosDevolvidoEClassificaCadaMaterial() {
        var projeto = projeto("T3-PROJ", null);
        var cabo = material("T3 Cabo");
        var cimento = material("T3 Cimento");
        var disjuntor = material("T3 Disjuntor");
        var tubo = material("T3 Tubo");
        previsto(projeto, cabo, 120);
        previsto(projeto, cimento, 40);
        previsto(projeto, disjuntor, 12);
        baixa(projeto, cabo, 95);
        devolucao(projeto, cabo, 15);
        baixa(projeto, cimento, 46);
        devolucao(projeto, cimento, 6);
        baixa(projeto, disjuntor, 14);
        baixa(projeto, tubo, 30);

        var consumo = service.consultar(projeto.getId());

        assertThat(consumo.materiaisPrevistos()).isEqualTo(3);
        assertThat(consumo.materiaisForaDoPrevisto()).isEqualTo(2);
        assertThat(item(consumo.itens(), "T3 Cabo")).isEqualTo(
                new ItemConsumo(cabo.getId(), "T3 Cabo", "unidades", 120, 95, 15, 80, 40, ConsumoProjetoService.DENTRO));
        assertThat(item(consumo.itens(), "T3 Cimento").diferenca()).isZero();
        assertThat(item(consumo.itens(), "T3 Cimento").situacao()).isEqualTo(ConsumoProjetoService.DENTRO);
        assertThat(item(consumo.itens(), "T3 Disjuntor").diferenca()).isEqualTo(-2);
        assertThat(item(consumo.itens(), "T3 Disjuntor").situacao()).isEqualTo(ConsumoProjetoService.ACIMA);
        assertThat(item(consumo.itens(), "T3 Tubo").previsto()).isNull();
        assertThat(item(consumo.itens(), "T3 Tubo").diferenca()).isNull();
        assertThat(item(consumo.itens(), "T3 Tubo").situacao()).isEqualTo(ConsumoProjetoService.FORA);
    }

    @Test
    void projetoSomaSuasOsMasOsConsideraSomenteOsProprios() {
        var projeto = projeto("T3-PAI", null);
        var os = projeto("T3-OS", projeto);
        var cabo = material("T3 Cabo OS");
        previsto(projeto, cabo, 10);
        previsto(os, cabo, 5);
        baixa(projeto, cabo, 4);
        baixa(os, cabo, 3);
        horas(projeto, "6.5");
        horas(os, "2");

        var doProjeto = service.consultar(projeto.getId());
        assertThat(doProjeto.itens()).singleElement().satisfies(i -> {
            assertThat(i.previsto()).isEqualTo(15);
            assertThat(i.consumido()).isEqualTo(7);
        });
        assertThat(doProjeto.horasApontadas()).isEqualByComparingTo("8.5");

        var daOs = service.consultar(os.getId());
        assertThat(daOs.itens()).singleElement().satisfies(i -> {
            assertThat(i.previsto()).isEqualTo(5);
            assertThat(i.consumido()).isEqualTo(3);
        });
        assertThat(daOs.horasApontadas()).isEqualByComparingTo("2");
    }

    @Test
    void projetoSemMovimentacaoMostraPrevistoComConsumoZeroESobraNaoDevolvidaNaoConta() {
        var projeto = projeto("T3-PARADO", null);
        var cabo = material("T3 Cabo Parado");
        previsto(projeto, cabo, 8);
        var sobra = sobra(projeto, cabo, 3);
        sobra.setDevolvida(false);
        sobras.save(sobra);

        var consumo = service.consultar(projeto.getId());
        assertThat(consumo.itens()).singleElement().satisfies(i -> {
            assertThat(i.baixado()).isZero();
            assertThat(i.devolvido()).isZero();
            assertThat(i.consumido()).isZero();
            assertThat(i.diferenca()).isEqualTo(8);
            assertThat(i.situacao()).isEqualTo(ConsumoProjetoService.DENTRO);
        });
        assertThat(consumo.materiaisForaDoPrevisto()).isZero();
        assertThat(consumo.horasApontadas()).isEqualByComparingTo("0");
    }

    @Test
    void devolucaoSemBaixaNaoGeraConsumoNegativo() {
        var projeto = projeto("T3-SOBRA", null);
        var cabo = material("T3 Cabo Sobra");
        previsto(projeto, cabo, 5);
        devolucao(projeto, cabo, 4);
        assertThat(service.consultar(projeto.getId()).itens()).singleElement()
                .satisfies(i -> assertThat(i.consumido()).isZero());
    }

    @Test
    void projetoInexistenteRetornaNaoEncontrado() {
        assertThatThrownBy(() -> service.consultar(999_999L)).isInstanceOf(NoSuchElementException.class);
    }

    // ---------- T4: comparativo do projeto ----------

    @Test
    void comparaValorVendidoComCustoDaUltimaCompraESomaAsOs() {
        var projeto = projeto("T4-PROJ", null);
        var os = projeto("T4-OS", projeto);
        var cabo = material("T4 Cabo");
        var tubo = material("T4 Tubo");
        venda(projeto, "50000.00");
        venda(os, "2500.00");
        baixa(projeto, cabo, 10);
        devolucao(projeto, cabo, 2);
        baixa(os, cabo, 2);
        baixa(os, tubo, 5);
        compra(cabo, 3.00, LocalDate.of(2026, 9, 1));
        compra(cabo, 4.50, LocalDate.of(2026, 10, 1));
        horas(projeto, "10");
        horas(os, "2.5");

        var comparativo = service.comparar("T4-PROJ");

        assertThat(comparativo.projetos()).singleElement().satisfies(l -> {
            assertThat(l.codigo()).isEqualTo("T4-PROJ");
            assertThat(l.valorVendido()).isEqualByComparingTo("52500.00");
            // Cabo: (10 - 2 + 2) x 4,50 da compra mais recente; tubo sem compra entra com custo zero.
            assertThat(l.custoMateriais()).isEqualByComparingTo("45.00");
            assertThat(l.materiaisSemCompra()).isEqualTo(1);
            assertThat(l.saldo()).isEqualByComparingTo("52455.00");
            assertThat(l.horasApontadas()).isEqualByComparingTo("12.5");
        });
        assertThat(comparativo.valorVendido()).isEqualByComparingTo("52500.00");
        assertThat(comparativo.saldo()).isEqualByComparingTo("52455.00");
        assertThat(comparativo.materiaisSemCompra()).isEqualTo(1);
    }

    @Test
    void comparativoListaSoProjetosEPesquisaPorCodigoNomeOuClienteSemAcentos() {
        var projeto = projeto("T4-BUSCA", null);
        projeto.setClienteNome("Indústria São José");
        projetos.save(projeto);
        projeto("T4-BUSCA-OS", projeto);

        assertThat(service.comparar("industria sao jose").projetos())
                .extracting(ConsumoProjetoService.ComparativoProjeto::codigo).containsExactly("T4-BUSCA");
        assertThat(service.comparar("t4-busca").projetos()).hasSize(1);
        assertThat(service.comparar("inexistente-t4").projetos()).isEmpty();
        assertThat(service.comparar("inexistente-t4").valorVendido()).isEqualByComparingTo("0");
    }

    // ---------- Acesso ----------

    @Test
    void apiExigeLoginELiberaGestorEAdministrador() throws Exception {
        var projeto = projeto("T3-API", null);
        mvc.perform(get("/api/comparativo-projetos")).andExpect(status().isUnauthorized());
        for (String email : new String[] {"rafael@empresa.com", "admin@empresa.com"}) {
            String token = token(email);
            mvc.perform(get("/api/consumo-projetos/" + projeto.getId()).header("Authorization", token))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.codigo").value("T3-API"));
            mvc.perform(get("/api/comparativo-projetos").header("Authorization", token))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.projetos").isArray());
        }
        mvc.perform(get("/api/consumo-projetos/999999").header("Authorization", token("rafael@empresa.com")))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"joao@empresa.com", "maria@empresa.com", "carlos@empresa.com", "ana@empresa.com", "pedro@empresa.com"})
    void outrosPerfisNaoAcessam(String email) throws Exception {
        String token = token(email);
        mvc.perform(get("/api/consumo-projetos/1").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(get("/api/comparativo-projetos").header("Authorization", token)).andExpect(status().isForbidden());
    }

    // ---------- Apoio ----------

    private static ItemConsumo item(java.util.List<ItemConsumo> itens, String material) {
        return itens.stream().filter(i -> i.material().equals(material)).findFirst().orElseThrow();
    }

    private ProjetoOs projeto(String codigo, ProjetoOs pai) {
        var p = new ProjetoOs();
        p.setCodigo(codigo);
        p.setNome("Projeto " + codigo);
        p.setClienteNome("Cliente de teste");
        if (pai != null) {
            p.setTipo(TipoProjetoOs.OS);
            p.setProjetoPai(pai);
        }
        return projetos.save(p);
    }

    private MaterialCatalogo material(String nome) {
        var m = new MaterialCatalogo();
        m.setNome(nome);
        m.setUnidadeMedida("unidades");
        m.setCategoria("Teste");
        m.setAtivo(true);
        return materiais.save(m);
    }

    private void previsto(ProjetoOs projeto, MaterialCatalogo material, int quantidade) {
        var item = new ItemListaMateriais();
        item.setProjetoOs(projeto);
        item.setMaterialCatalogo(material);
        item.setQuantidadePrevista(quantidade);
        lista.save(item);
    }

    private void baixa(ProjetoOs projeto, MaterialCatalogo material, int quantidade) {
        var m = new MovimentacaoEstoque();
        m.setMaterial(material);
        m.setProjetoOs(projeto);
        m.setTipo(MovimentacaoEstoque.BAIXA);
        m.setQuantidade(quantidade);
        m.setDataMovimentacao(LocalDate.now());
        movimentacoes.save(m);
    }

    private SobraMaterial sobra(ProjetoOs projeto, MaterialCatalogo material, int quantidade) {
        var s = new SobraMaterial();
        s.setMaterial(material);
        s.setProjetoOs(projeto);
        s.setQuantidade(quantidade);
        s.setDataRegistro(LocalDate.now());
        s.setDevolvida(true);
        s.setDataDevolucao(LocalDate.now());
        return sobras.save(s);
    }

    private void devolucao(ProjetoOs projeto, MaterialCatalogo material, int quantidade) {
        sobra(projeto, material, quantidade);
    }

    private void horas(ProjetoOs projeto, String quantidade) {
        var a = new ApontamentoHoras();
        a.setProjetoOs(projeto);
        a.setUsuario(usuarios.findByEmail("joao@empresa.com").orElseThrow());
        a.setData(LocalDate.now());
        a.setHoras(new BigDecimal(quantidade));
        a.setAtividade("Teste");
        apontamentos.save(a);
    }

    private void venda(ProjetoOs projeto, String valor) {
        var c = new OrcamentoComercial();
        c.setProjetoOs(projeto);
        c.setClienteNome("Cliente de teste");
        c.setLevantamentoTecnico("Teste");
        c.setPrazoEstimadoDias(10);
        c.setPrecoEstimado(BigDecimal.TEN);
        c.setEtapa("Venda");
        c.setValorVenda(new BigDecimal(valor));
        cards.save(c);
    }

    private void compra(MaterialCatalogo material, double valorUnitario, LocalDate data) {
        var s = new Solicitacao();
        s.setMaterialCatalogo(material);
        s.setMaterial(material.getNome());
        s.setSolicitante(usuarios.findByEmail("joao@empresa.com").orElseThrow());
        s.setQuantidade(1);
        s.setUnidade("unidades");
        s.setStatus("Concluída");
        s.setDataSolicitacao(data);
        s = solicitacoes.save(s);
        var c = new Compra();
        c.setSolicitacao(s);
        c.setDataPedido(data);
        c.setValorUnitarioFinal(valorUnitario);
        compras.save(c);
    }

    private String token(String email) throws Exception {
        String resposta = mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"senha\":\"123123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(resposta, "$.token");
    }
}
