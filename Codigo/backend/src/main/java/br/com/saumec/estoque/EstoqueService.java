package br.com.saumec.estoque;

import br.com.saumec.estoque.MovimentacaoEstoqueRepository.SaldoMaterial;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.solicitacao.Solicitacao;

import java.text.Collator;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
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
    private final ProjetoOsRepository projetoOsRepository;

    public EstoqueService(
            MovimentacaoEstoqueRepository movimentacaoRepository,
            MaterialCatalogoRepository materialRepository,
            ProjetoOsRepository projetoOsRepository
    ) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.materialRepository = materialRepository;
        this.projetoOsRepository = projetoOsRepository;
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
    // Usa o material do catalogo escolhido na solicitacao. Solicitacoes antigas,
    // sem esse vinculo, sao procuradas pelo nome (sem diferenciar maiusculas
    // nem acentos). Se o material nao existir no catalogo, o recebimento inteiro
    // e recusado, para o saldo nunca ficar errado.
    @Transactional
    public MovimentacaoEstoque registrarEntrada(Solicitacao solicitacao, Integer quantidade, String observacao) {
        MaterialCatalogo material = solicitacao.getMaterialCatalogo() != null
                ? solicitacao.getMaterialCatalogo()
                : buscarPeloNome(solicitacao.getMaterial());

        if (material == null) {
            throw new IllegalStateException("O material \"" + solicitacao.getMaterial()
                    + "\" não está no catálogo. Cadastre-o no catálogo antes de confirmar o recebimento.");
        }

        MovimentacaoEstoque entrada = new MovimentacaoEstoque();
        entrada.setMaterial(material);
        entrada.setTipo(MovimentacaoEstoque.ENTRADA);
        entrada.setQuantidade(quantidade);
        entrada.setDataMovimentacao(LocalDate.now());
        entrada.setObservacao(observacao);

        return movimentacaoRepository.save(entrada);
    }

    // Chamado quando uma sobra de Projeto/OS volta ao almoxarifado (Sprint 4).
    // A devolucao soma ao saldo como uma entrada.
    @Transactional
    public MovimentacaoEstoque registrarDevolucao(MaterialCatalogo material, Integer quantidade, String observacao) {
        MovimentacaoEstoque devolucao = new MovimentacaoEstoque();
        devolucao.setMaterial(material);
        devolucao.setTipo(MovimentacaoEstoque.DEVOLUCAO);
        devolucao.setQuantidade(quantidade);
        devolucao.setDataMovimentacao(LocalDate.now());
        devolucao.setObservacao(observacao);
        return movimentacaoRepository.save(devolucao);
    }

    @Transactional
    public void registrarBaixa(BaixaMaterialRequest dados) {
        if (dados == null || dados.materialId() == null || dados.materialId() <= 0) {
            throw new IllegalArgumentException("Selecione um material válido.");
        }
        if (dados.quantidade() == null || dados.quantidade() <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (dados.projetoOsId() == null || dados.projetoOsId() <= 0) {
            throw new IllegalArgumentException("Selecione um Projeto/OS válido.");
        }

        MaterialCatalogo material = materialRepository.buscarPorIdComBloqueio(dados.materialId())
                .orElseThrow(() -> new NoSuchElementException("Material não encontrado."));
        if (!material.isAtivo()) {
            throw new IllegalStateException("Não é possível registrar baixa de um material inativo.");
        }

        ProjetoOs projetoOs = projetoOsRepository.findById(dados.projetoOsId())
                .orElseThrow(() -> new NoSuchElementException("Projeto/OS não encontrado."));
        if (!projetoOs.isAtivo()) {
            throw new IllegalStateException("Não é possível registrar baixa para um Projeto/OS inativo.");
        }

        long saldoDisponivel = obterSaldo(material.getId());
        if (saldoDisponivel < dados.quantidade()) {
            throw new IllegalStateException(
                    "Saldo insuficiente. Disponível: " + saldoDisponivel + ".");
        }

        MovimentacaoEstoque baixa = new MovimentacaoEstoque();
        baixa.setMaterial(material);
        baixa.setProjetoOs(projetoOs);
        baixa.setTipo(MovimentacaoEstoque.BAIXA);
        baixa.setQuantidade(dados.quantidade());
        baixa.setDataMovimentacao(LocalDate.now());
        movimentacaoRepository.save(baixa);
    }

    @Transactional(readOnly = true)
    public long obterSaldo(Long materialId) {
        if (!materialRepository.existsById(materialId)) {
            throw new NoSuchElementException("Material não encontrado.");
        }
        Long saldo = movimentacaoRepository.calcularSaldo(materialId);
        return saldo == null ? 0L : saldo;
    }

    private MaterialCatalogo buscarPeloNome(String nomeMaterial) {
        String nomeProcurado = normalizar(nomeMaterial);

        for (MaterialCatalogo material : materialRepository.findAll()) {
            if (normalizar(material.getNome()).equals(nomeProcurado)) {
                return material;
            }
        }

        log.warn("Material \"{}\" não encontrado no catálogo.", nomeMaterial);
        return null;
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

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        String semAcentos = ACENTOS
                .matcher(Normalizer.normalize(texto, Normalizer.Form.NFD))
                .replaceAll("");

        return semAcentos.toLowerCase(Locale.ROOT).trim();
    }

}
