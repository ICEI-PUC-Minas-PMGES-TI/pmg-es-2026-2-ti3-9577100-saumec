package br.com.saumec.estoque;

import br.com.saumec.estoque.MovimentacaoEstoqueRepository.SaldoMaterial;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;

import java.text.Collator;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstoqueService {

    private static final Logger log = LoggerFactory.getLogger(EstoqueService.class);

    private static final Pattern ACENTOS = Pattern.compile("\\p{M}");

    private static final int TAMANHO_MAXIMO_PAGINA = 100;

    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final MaterialCatalogoRepository materialRepository;

    public EstoqueService(
            MovimentacaoEstoqueRepository movimentacaoRepository,
            MaterialCatalogoRepository materialRepository
    ) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.materialRepository = materialRepository;
    }

    public PaginaEstoque consultar(
            String busca,
            String ordenarPor,
            String direcao,
            int pagina,
            int tamanho) {

        Map<Long, SaldoMaterial> saldos = new HashMap<>();

        for (SaldoMaterial saldo : movimentacaoRepository.calcularSaldos()) {
            saldos.put(saldo.getMaterialId(), saldo);
        }

        String termo = normalizar(busca);
        List<SaldoEstoque> encontrados = new ArrayList<>();

        for (MaterialCatalogo material : materialRepository.findAll()) {

            if (!termo.isEmpty()
                    && !normalizar(material.getNome()).contains(termo)
                    && !normalizar(material.getCategoria()).contains(termo)) {
                continue;
            }

            SaldoMaterial saldo = saldos.get(material.getId());

            // Material sem nenhuma movimentacao aparece com saldo 0.
            encontrados.add(new SaldoEstoque(
                    material.getId(),
                    material.getNome(),
                    material.getCategoria(),
                    material.getUnidadeMedida(),
                    saldo == null ? 0L : saldo.getSaldo(),
                    saldo == null ? null : saldo.getUltimaMovimentacao()
            ));
        }

        encontrados.sort(comparador(ordenarPor, direcao));

        int tamanhoValido = Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO_PAGINA);
        int total = encontrados.size();
        int totalPaginas = Math.max(1, (total + tamanhoValido - 1) / tamanhoValido);
        int paginaValida = Math.min(Math.max(pagina, 1), totalPaginas);
        int inicio = (paginaValida - 1) * tamanhoValido;
        int fim = Math.min(inicio + tamanhoValido, total);

        return new PaginaEstoque(
                new ArrayList<>(encontrados.subList(inicio, fim)),
                total,
                paginaValida,
                totalPaginas
        );
    }

    // Chamado quando o almoxarifado confirma um recebimento (T5).
    // A solicitacao guarda o material como texto, entao procuramos no
    // catalogo pelo nome, sem diferenciar maiusculas nem acentos.
    @Transactional
    public void registrarEntrada(String nomeMaterial, Integer quantidade, String observacao) {
        String nomeProcurado = normalizar(nomeMaterial);

        for (MaterialCatalogo material : materialRepository.findAll()) {

            if (normalizar(material.getNome()).equals(nomeProcurado)) {
                MovimentacaoEstoque entrada = new MovimentacaoEstoque();
                entrada.setMaterial(material);
                entrada.setTipo(MovimentacaoEstoque.ENTRADA);
                entrada.setQuantidade(quantidade);
                entrada.setDataMovimentacao(LocalDate.now());
                entrada.setObservacao(observacao);

                movimentacaoRepository.save(entrada);
                return;
            }
        }

        log.warn("Recebimento de \"{}\" nao entrou no saldo: material nao esta no catalogo.",
                nomeMaterial);
    }

    private Comparator<SaldoEstoque> comparador(String ordenarPor, String direcao) {
        Collator textoPtBr = Collator.getInstance(new Locale("pt", "BR"));
        textoPtBr.setStrength(Collator.PRIMARY);

        Comparator<SaldoEstoque> porMaterial =
                Comparator.comparing(SaldoEstoque::getMaterial, textoPtBr);

        Comparator<SaldoEstoque> comparador = switch (ordenarPor == null ? "" : ordenarPor) {
            case "categoria" -> Comparator.comparing(SaldoEstoque::getCategoria, textoPtBr);
            case "unidade" -> Comparator.comparing(SaldoEstoque::getUnidade, textoPtBr);
            case "saldo" -> Comparator.comparing(SaldoEstoque::getSaldo);
            case "ultimaMovimentacao" -> Comparator.comparing(
                    SaldoEstoque::getUltimaMovimentacao,
                    Comparator.nullsFirst(Comparator.naturalOrder()));
            default -> porMaterial;
        };

        if ("desc".equalsIgnoreCase(direcao)) {
            comparador = comparador.reversed();
        }

        // Empate (ex.: mesmo saldo) fica em ordem alfabetica.
        return comparador.thenComparing(porMaterial);
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        String semAcentos = ACENTOS
                .matcher(Normalizer.normalize(texto, Normalizer.Form.NFD))
                .replaceAll("");

        return semAcentos.toLowerCase(Locale.ROOT).trim();
    }

}
