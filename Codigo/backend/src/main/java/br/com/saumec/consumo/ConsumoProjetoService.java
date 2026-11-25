package br.com.saumec.consumo;

import br.com.saumec.apontamentohoras.ApontamentoHoras;
import br.com.saumec.apontamentohoras.ApontamentoHorasRepository;
import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.estoque.MovimentacaoEstoque;
import br.com.saumec.estoque.MovimentacaoEstoqueRepository;
import br.com.saumec.listamateriais.ItemListaMateriais;
import br.com.saumec.listamateriais.ItemListaMateriaisRepository;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.orcamento.DesfechoOrcamento;
import br.com.saumec.orcamento.OrcamentoComercial;
import br.com.saumec.orcamento.OrcamentoComercialRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.projeto.TipoProjetoOs;
import br.com.saumec.sobra.SobraMaterial;
import br.com.saumec.sobra.SobraMaterialRepository;
import br.com.saumec.solicitacao.Solicitacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Collator;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consumo por projeto (RF36/T3) e comparativo do projeto (RF41/T4).
 *
 * Nada é gravado: as duas telas são calculadas a partir da lista de materiais
 * (T1), das baixas de estoque, das sobras devolvidas, das horas apontadas (T2),
 * do valor da venda do card e das compras registradas.
 */
@Service
public class ConsumoProjetoService {

    public static final String DENTRO = "Dentro do previsto";
    public static final String ACIMA = "Acima do previsto";
    public static final String FORA = "Fora da lista";

    private final ProjetoOsRepository projetos;
    private final ItemListaMateriaisRepository listaMateriais;
    private final MovimentacaoEstoqueRepository movimentacoes;
    private final SobraMaterialRepository sobras;
    private final ApontamentoHorasRepository apontamentos;
    private final OrcamentoComercialRepository orcamentos;
    private final CompraRepository compras;
    private final MaterialCatalogoRepository materiais;

    public ConsumoProjetoService(
            ProjetoOsRepository projetos,
            ItemListaMateriaisRepository listaMateriais,
            MovimentacaoEstoqueRepository movimentacoes,
            SobraMaterialRepository sobras,
            ApontamentoHorasRepository apontamentos,
            OrcamentoComercialRepository orcamentos,
            CompraRepository compras,
            MaterialCatalogoRepository materiais) {
        this.projetos = projetos;
        this.listaMateriais = listaMateriais;
        this.movimentacoes = movimentacoes;
        this.sobras = sobras;
        this.apontamentos = apontamentos;
        this.orcamentos = orcamentos;
        this.compras = compras;
        this.materiais = materiais;
    }

    // ---------- Respostas da API ----------

    public record ItemConsumo(Long materialId, String material, String unidade, Integer previsto,
            long baixado, long devolvido, long consumido, Integer diferenca, String situacao) {
    }

    public record ConsumoProjeto(Long projetoOsId, String codigo, String nome, String tipo,
            int materiaisPrevistos, int materiaisForaDoPrevisto, BigDecimal horasApontadas,
            List<ItemConsumo> itens) {
    }

    public record ComparativoProjeto(Long projetoId, String codigo, String nome, String cliente,
            BigDecimal valorVendido, BigDecimal custoMateriais, int materiaisSemCompra,
            BigDecimal saldo, BigDecimal horasApontadas) {
    }

    public record Comparativo(BigDecimal valorVendido, BigDecimal custoMateriais, int materiaisSemCompra,
            BigDecimal saldo, BigDecimal horasApontadas, List<ComparativoProjeto> projetos) {
    }

    // ---------- T3: consumo por projeto (UC37) ----------

    @Transactional(readOnly = true)
    public ConsumoProjeto consultar(Long projetoOsId) {
        ProjetoOs projeto = projetos.findById(projetoOsId)
                .orElseThrow(() -> new NoSuchElementException("Projeto/OS não encontrado."));

        Set<Long> ids = registrosConsiderados(projeto);
        Dados dados = carregar(ids);
        List<ItemConsumo> itens = consolidarMateriais(ids, dados);

        int previstos = (int) itens.stream().filter(i -> i.previsto() != null).count();
        int foraDoPrevisto = (int) itens.stream().filter(i -> !DENTRO.equals(i.situacao())).count();

        return new ConsumoProjeto(projeto.getId(), projeto.getCodigo(), projeto.getNome(),
                projeto.getTipo().name(), previstos, foraDoPrevisto, somarHoras(ids, dados), itens);
    }

    // ---------- T4: comparativo do projeto (UC39) ----------

    @Transactional(readOnly = true)
    public Comparativo comparar(String busca) {
        List<ProjetoOs> todos = projetos.findAll();
        Set<Long> todosIds = new HashSet<>();
        todos.forEach(p -> todosIds.add(p.getId()));

        Dados dados = carregar(todosIds);
        Map<Long, BigDecimal> precos = ultimoPrecoPorMaterial();
        String termo = normalizar(busca);

        Collator textoPtBr = Collator.getInstance(new Locale("pt", "BR"));
        textoPtBr.setStrength(Collator.PRIMARY);

        List<ComparativoProjeto> linhas = new ArrayList<>();
        for (ProjetoOs projeto : todos) {
            // Cada linha é um projeto, já somado às suas OS (RN08).
            if (projeto.getTipo() != TipoProjetoOs.PROJETO) {
                continue;
            }
            if (!termo.isEmpty()
                    && !normalizar(projeto.getCodigo()).contains(termo)
                    && !normalizar(projeto.getNome()).contains(termo)
                    && !normalizar(projeto.getClienteNome()).contains(termo)) {
                continue;
            }

            Set<Long> ids = new HashSet<>();
            ids.add(projeto.getId());
            todos.stream()
                    .filter(os -> os.getProjetoPai() != null && projeto.getId().equals(os.getProjetoPai().getId()))
                    .forEach(os -> ids.add(os.getId()));

            BigDecimal custo = BigDecimal.ZERO;
            int semCompra = 0;
            for (ItemConsumo item : consolidarMateriais(ids, dados)) {
                if (item.consumido() <= 0) {
                    continue;
                }
                // RN09: consumido × valor unitário final da compra mais recente.
                BigDecimal preco = precos.get(item.materialId());
                if (preco == null) {
                    semCompra++;
                } else {
                    custo = custo.add(preco.multiply(BigDecimal.valueOf(item.consumido())));
                }
            }
            custo = custo.setScale(2, RoundingMode.HALF_UP);
            BigDecimal vendido = somarVendas(ids, dados).setScale(2, RoundingMode.HALF_UP);

            // RN10: o saldo não considera as horas.
            linhas.add(new ComparativoProjeto(projeto.getId(), projeto.getCodigo(), projeto.getNome(),
                    projeto.getClienteNome(), vendido, custo, semCompra, vendido.subtract(custo),
                    somarHoras(ids, dados)));
        }
        linhas.sort(Comparator.comparing(ComparativoProjeto::codigo, textoPtBr));

        BigDecimal vendido = BigDecimal.ZERO.setScale(2);
        BigDecimal custo = BigDecimal.ZERO.setScale(2);
        BigDecimal horas = BigDecimal.ZERO.setScale(2);
        int semCompra = 0;
        for (ComparativoProjeto linha : linhas) {
            vendido = vendido.add(linha.valorVendido());
            custo = custo.add(linha.custoMateriais());
            horas = horas.add(linha.horasApontadas());
            semCompra += linha.materiaisSemCompra();
        }
        return new Comparativo(vendido, custo, semCompra, vendido.subtract(custo), horas, linhas);
    }

    // ---------- UC38: consolidar consumo do projeto ----------

    /** RN08: o projeto soma os próprios registros e os das suas OS; a OS só os seus. */
    private Set<Long> registrosConsiderados(ProjetoOs projeto) {
        Set<Long> ids = new HashSet<>();
        ids.add(projeto.getId());
        if (projeto.getTipo() == TipoProjetoOs.PROJETO) {
            projetos.findByProjetoPaiId(projeto.getId()).forEach(os -> ids.add(os.getId()));
        }
        return ids;
    }

    private record Dados(List<ItemListaMateriais> previstos, List<MovimentacaoEstoque> baixas,
            List<SobraMaterial> devolucoes, List<ApontamentoHoras> horas, List<OrcamentoComercial> vendas) {
    }

    private Dados carregar(Set<Long> ids) {
        if (ids.isEmpty()) {
            return new Dados(List.of(), List.of(), List.of(), List.of(), List.of());
        }
        return new Dados(
                listaMateriais.findByProjetoOsIdIn(ids),
                movimentacoes.findByTipoAndProjetoOsIdIn(MovimentacaoEstoque.BAIXA, ids),
                sobras.findByDevolvidaTrueAndProjetoOsIdIn(ids),
                apontamentos.findByProjetoOsIdIn(ids),
                orcamentos.findByProjetoOsIdIn(ids));
    }

    private static final class Acumulado {
        MaterialCatalogo material;
        Integer previsto;
        long baixado;
        long devolvido;
    }

    private List<ItemConsumo> consolidarMateriais(Set<Long> ids, Dados dados) {
        Map<Long, Acumulado> porMaterial = new LinkedHashMap<>();

        for (ItemListaMateriais item : dados.previstos()) {
            if (ids.contains(item.getProjetoOs().getId())) {
                Acumulado a = acumulado(porMaterial, item.getMaterialCatalogo());
                a.previsto = (a.previsto == null ? 0 : a.previsto) + item.getQuantidadePrevista();
            }
        }
        for (MovimentacaoEstoque baixa : dados.baixas()) {
            if (ids.contains(baixa.getProjetoOs().getId())) {
                acumulado(porMaterial, baixa.getMaterial()).baixado += baixa.getQuantidade();
            }
        }
        for (SobraMaterial sobra : dados.devolucoes()) {
            if (ids.contains(sobra.getProjetoOs().getId())) {
                acumulado(porMaterial, sobra.getMaterial()).devolvido += sobra.getQuantidade();
            }
        }

        Collator textoPtBr = Collator.getInstance(new Locale("pt", "BR"));
        textoPtBr.setStrength(Collator.PRIMARY);

        List<ItemConsumo> itens = new ArrayList<>();
        for (Acumulado a : porMaterial.values()) {
            // RN07: consumido = baixado - devolvido. Sobra devolvida sem baixa
            // registrada (anterior à baixa por Projeto/OS) não gera consumo negativo.
            long consumido = Math.max(0, a.baixado - a.devolvido);
            String situacao;
            Integer diferenca = null;
            if (a.previsto == null) {
                situacao = FORA;
            } else {
                diferenca = (int) (a.previsto - consumido);
                situacao = consumido > a.previsto ? ACIMA : DENTRO;
            }
            itens.add(new ItemConsumo(a.material.getId(), a.material.getNome(), a.material.getUnidadeMedida(),
                    a.previsto, a.baixado, a.devolvido, consumido, diferenca, situacao));
        }
        itens.sort(Comparator.comparing(ItemConsumo::material, textoPtBr));
        return itens;
    }

    private static Acumulado acumulado(Map<Long, Acumulado> mapa, MaterialCatalogo material) {
        return mapa.computeIfAbsent(material.getId(), id -> {
            Acumulado a = new Acumulado();
            a.material = material;
            return a;
        });
    }

    private static BigDecimal somarHoras(Set<Long> ids, Dados dados) {
        BigDecimal total = BigDecimal.ZERO;
        for (ApontamentoHoras apontamento : dados.horas()) {
            if (ids.contains(apontamento.getProjetoOs().getId()) && apontamento.getHoras() != null) {
                total = total.add(apontamento.getHoras());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /** RN11: soma do Valor da venda dos cards vinculados ao projeto e às suas OS. */
    private static BigDecimal somarVendas(Set<Long> ids, Dados dados) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrcamentoComercial orcamento : dados.vendas()) {
            if (orcamento.getValorVenda() != null
                    && orcamento.getDesfecho() != DesfechoOrcamento.PERDIDO
                    && ids.contains(orcamento.getProjetoOs().getId())) {
                total = total.add(orcamento.getValorVenda());
            }
        }
        return total;
    }

    /**
     * RN09: valor unitário final da compra mais recente de cada material.
     * Usa o material do catálogo escolhido na solicitação; solicitações antigas,
     * sem esse vínculo, são ligadas ao catálogo pelo nome.
     */
    private Map<Long, BigDecimal> ultimoPrecoPorMaterial() {
        Map<String, Long> idPorNome = new HashMap<>();
        for (MaterialCatalogo material : materiais.findAll()) {
            idPorNome.putIfAbsent(normalizar(material.getNome()), material.getId());
        }

        Map<Long, Compra> maisRecente = new HashMap<>();
        Comparator<Compra> recente = Comparator
                .comparing(ConsumoProjetoService::dataDaCompra, Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(Compra::getId);

        for (Compra compra : compras.findByValorUnitarioFinalNotNull()) {
            Solicitacao solicitacao = compra.getSolicitacao();
            if (solicitacao == null) {
                continue;
            }
            Long materialId = solicitacao.getMaterialCatalogo() != null
                    ? solicitacao.getMaterialCatalogo().getId()
                    : idPorNome.get(normalizar(solicitacao.getMaterial()));
            if (materialId != null) {
                maisRecente.merge(materialId, compra, (a, b) -> recente.compare(a, b) >= 0 ? a : b);
            }
        }

        Map<Long, BigDecimal> precos = new HashMap<>();
        maisRecente.forEach((id, compra) -> precos.put(id, BigDecimal.valueOf(compra.getValorUnitarioFinal())));
        return precos;
    }

    private static LocalDate dataDaCompra(Compra compra) {
        return compra.getDataPedido() != null ? compra.getDataPedido() : compra.getDataRecebimento();
    }

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }
}
