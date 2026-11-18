package br.com.saumec.estoque;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.recebimento.RecebimentoRequest;
import br.com.saumec.recebimento.RecebimentoService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Cada teste roda numa transacao que e desfeita no final,
// entao os dados criados aqui nao sobram para o proximo teste.
@SpringBootTest
@Transactional
class EstoqueServiceTest {

    @Autowired
    private EstoqueService service;

    @Autowired
    private MaterialCatalogoRepository materialRepository;

    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoRepository;

    @Autowired
    private ProjetoOsRepository projetoOsRepository;

    @Autowired
    private RecebimentoService recebimentoService;

    @Test
    void saldoSomaEntradasEDescontaBaixas() {
        MaterialCatalogo material = criarMaterial("Material Teste Saldo");
        movimentar(material, MovimentacaoEstoque.ENTRADA, 10, LocalDate.of(2026, 10, 1));
        movimentar(material, MovimentacaoEstoque.ENTRADA, 5, LocalDate.of(2026, 10, 2));
        movimentar(material, MovimentacaoEstoque.BAIXA, 3, LocalDate.of(2026, 10, 3));

        SaldoEstoque item = buscarUnico("Material Teste Saldo");

        assertThat(item.getSaldo()).isEqualTo(12L);
        assertThat(item.getUltimaMovimentacao()).isEqualTo(LocalDate.of(2026, 10, 3));
    }

    @Test
    void materialSemMovimentacaoTemSaldoZero() {
        criarMaterial("Material Sem Movimento");

        SaldoEstoque item = buscarUnico("Material Sem Movimento");

        assertThat(item.getSaldo()).isZero();
        assertThat(item.getUltimaMovimentacao()).isNull();
    }

    @Test
    void baixaDeTudoDeixaSaldoZero() {
        MaterialCatalogo material = criarMaterial("Material Zerado");
        movimentar(material, MovimentacaoEstoque.ENTRADA, 4, LocalDate.of(2026, 9, 1));
        movimentar(material, MovimentacaoEstoque.BAIXA, 4, LocalDate.of(2026, 9, 2));

        SaldoEstoque item = buscarUnico("Material Zerado");

        assertThat(item.getSaldo()).isZero();
        assertThat(item.getUltimaMovimentacao()).isEqualTo(LocalDate.of(2026, 9, 2));
    }

    @Test
    void baixaRegistraConsumoVinculadoEAtualizaSaldo() {
        MaterialCatalogo material = criarMaterial("Material para baixa");
        movimentar(material, MovimentacaoEstoque.ENTRADA, 10, LocalDate.of(2026, 10, 1));
        ProjetoOs projetoOs = criarProjetoOs("PROJ-BAIXA");

        service.registrarBaixa(new BaixaMaterialRequest(
                material.getId(), 4, projetoOs.getId()));

        assertThat(service.obterSaldo(material.getId())).isEqualTo(6);
        assertThat(movimentacaoRepository.findAll())
                .filteredOn(movimentacao -> material.getId().equals(movimentacao.getMaterial().getId())
                        && MovimentacaoEstoque.BAIXA.equals(movimentacao.getTipo()))
                .singleElement()
                .satisfies(movimentacao -> {
                    assertThat(movimentacao.getQuantidade()).isEqualTo(4);
                    assertThat(movimentacao.getProjetoOs().getId()).isEqualTo(projetoOs.getId());
                });
    }

    @Test
    void baixaAcimaDoSaldoDisponivelERecusadaSemCriarMovimentacao() {
        MaterialCatalogo material = criarMaterial("Material com saldo limitado");
        movimentar(material, MovimentacaoEstoque.ENTRADA, 3, LocalDate.of(2026, 10, 1));
        ProjetoOs projetoOs = criarProjetoOs("PROJ-LIMITADO");

        assertThatThrownBy(() -> service.registrarBaixa(
                new BaixaMaterialRequest(material.getId(), 4, projetoOs.getId())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Saldo insuficiente");

        assertThat(service.obterSaldo(material.getId())).isEqualTo(3);
        assertThat(movimentacaoRepository.findAll())
                .noneMatch(movimentacao -> movimentacao.getMaterial().getId().equals(material.getId())
                        && MovimentacaoEstoque.BAIXA.equals(movimentacao.getTipo()));
    }

    @Test
    void baixaNaoAceitaQuantidadeNulaOuZero() {
        MaterialCatalogo material = criarMaterial("Material quantidade inválida");
        ProjetoOs projetoOs = criarProjetoOs("PROJ-QUANTIDADE");

        assertThatThrownBy(() -> service.registrarBaixa(
                new BaixaMaterialRequest(material.getId(), 0, projetoOs.getId())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maior que zero");
        assertThatThrownBy(() -> service.registrarBaixa(
                new BaixaMaterialRequest(material.getId(), null, projetoOs.getId())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    void buscaEncontraParteDoNomeSemDiferenciarMaiusculasNemAcentos() {
        criarMaterial("Válvula de Retenção Teste");

        assertThat(service.consultar("VALVULA DE RETENCAO", "material", "asc", 1, 10).getTotal())
                .isEqualTo(1);
        assertThat(service.consultar("retenção", "material", "asc", 1, 10).getTotal())
                .isEqualTo(1);
        assertThat(service.consultar("material que nao existe", "material", "asc", 1, 10).getTotal())
                .isZero();
    }

    @Test
    void buscaTambemFiltraPelaCategoria() {
        PaginaEstoque pagina = service.consultar("hidraulica", "material", "asc", 1, 10);

        assertThat(pagina.getItens())
                .isNotEmpty()
                .allSatisfy(item -> assertThat(item.getCategoria()).isEqualTo("Hidráulica"));
    }

    @Test
    void paginacaoDevolveSoOsItensDaPaginaPedida() {
        for (int numero = 1; numero <= 25; numero++) {
            criarMaterial(String.format("Paginacao Teste %02d", numero));
        }

        PaginaEstoque primeira = service.consultar("paginacao teste", "material", "asc", 1, 10);
        PaginaEstoque ultima = service.consultar("paginacao teste", "material", "asc", 3, 10);

        assertThat(primeira.getTotal()).isEqualTo(25);
        assertThat(primeira.getTotalPaginas()).isEqualTo(3);
        assertThat(primeira.getItens()).hasSize(10);
        assertThat(primeira.getItens().get(0).getMaterial()).isEqualTo("Paginacao Teste 01");

        assertThat(ultima.getPagina()).isEqualTo(3);
        assertThat(ultima.getItens()).hasSize(5);
        assertThat(ultima.getItens().get(0).getMaterial()).isEqualTo("Paginacao Teste 21");
    }

    @Test
    void ordenaPeloSaldoDoMaiorParaOMenor() {
        MaterialCatalogo pouco = criarMaterial("Ordenacao Teste A");
        MaterialCatalogo muito = criarMaterial("Ordenacao Teste B");
        movimentar(pouco, MovimentacaoEstoque.ENTRADA, 2, LocalDate.of(2026, 10, 1));
        movimentar(muito, MovimentacaoEstoque.ENTRADA, 50, LocalDate.of(2026, 10, 1));

        List<SaldoEstoque> itens =
                service.consultar("ordenacao teste", "saldo", "desc", 1, 10).getItens();

        assertThat(itens).extracting(SaldoEstoque::getMaterial)
                .containsExactly("Ordenacao Teste B", "Ordenacao Teste A");
    }

    @Test
    void recebimentoConfirmadoAumentaOSaldo() {
        long saldoAntes = buscarUnico("Cimento CP-II").getSaldo();

        // Compra 1 do data.sql: 30 sacos de Cimento CP-II aguardando recebimento.
        RecebimentoRequest recebimento = new RecebimentoRequest();
        recebimento.setQuantidadeRecebida(30);
        recebimentoService.confirmar(1L, recebimento);

        assertThat(buscarUnico("Cimento CP-II").getSaldo()).isEqualTo(saldoAntes + 30);
    }

    @Test
    void consultaCom5000MateriaisRespondeRapidoEDevolveSoUmaPagina() {
        List<MaterialCatalogo> materiais = new ArrayList<>();

        for (int numero = 1; numero <= 5000; numero++) {
            MaterialCatalogo material = new MaterialCatalogo();
            material.setNome("Carga " + numero);
            material.setDescricao("Material para teste de carga");
            material.setUnidadeMedida("unidades");
            material.setCategoria("Carga");
            materiais.add(material);
        }

        materialRepository.saveAll(materiais);

        long inicio = System.currentTimeMillis();
        PaginaEstoque pagina = service.consultar(null, "material", "asc", 1, 10);
        long duracao = System.currentTimeMillis() - inicio;

        assertThat(pagina.getTotal()).isGreaterThanOrEqualTo(5000);
        assertThat(pagina.getItens()).hasSize(10);
        assertThat(duracao).isLessThan(3000);
    }

    private MaterialCatalogo criarMaterial(String nome) {
        MaterialCatalogo material = new MaterialCatalogo();
        material.setNome(nome);
        material.setDescricao("Material criado pelo teste");
        material.setUnidadeMedida("unidades");
        material.setCategoria("Categoria de teste");

        return materialRepository.save(material);
    }

    private ProjetoOs criarProjetoOs(String codigo) {
        ProjetoOs projetoOs = new ProjetoOs();
        projetoOs.setCodigo(codigo);
        projetoOs.setNome("Projeto para teste de baixa");
        return projetoOsRepository.save(projetoOs);
    }

    private void movimentar(MaterialCatalogo material, String tipo, int quantidade, LocalDate data) {
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setMaterial(material);
        movimentacao.setTipo(tipo);
        movimentacao.setQuantidade(quantidade);
        movimentacao.setDataMovimentacao(data);

        movimentacaoRepository.save(movimentacao);
    }

    private SaldoEstoque buscarUnico(String nome) {
        PaginaEstoque pagina = service.consultar(nome, "material", "asc", 1, 10);

        assertThat(pagina.getItens()).hasSize(1);

        return pagina.getItens().get(0);
    }

}
