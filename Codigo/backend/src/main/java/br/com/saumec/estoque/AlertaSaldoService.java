package br.com.saumec.estoque;

import br.com.saumec.estoque.MovimentacaoEstoqueRepository.SaldoMaterial;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.solicitacao.StatusSolicitacao;
import br.com.saumec.sobra.SobraMaterialRepository;
import br.com.saumec.sobra.SobraMaterialRepository.SaldoSobra;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * RF30 (T4): avisa o comprador quando o material de uma solicitação já tem
 * saldo em estoque. Só vale antes da compra e não impede a cotação.
 * Sobras registradas e ainda não devolvidas também contam como saldo
 * disponível; depois da devolução elas entram pela movimentação de estoque.
 */
@Service
public class AlertaSaldoService {

    private static final Set<StatusSolicitacao> ANTES_DA_COMPRA = EnumSet.of(
            StatusSolicitacao.PENDENTE,
            StatusSolicitacao.EM_ANALISE,
            StatusSolicitacao.COTADO,
            StatusSolicitacao.AGUARDANDO_APROVACAO);

    private final SolicitacaoRepository solicitacaoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final MaterialCatalogoRepository materialRepository;
    private final SobraMaterialRepository sobraRepository;

    public AlertaSaldoService(
            SolicitacaoRepository solicitacaoRepository,
            MovimentacaoEstoqueRepository movimentacaoRepository,
            MaterialCatalogoRepository materialRepository,
            SobraMaterialRepository sobraRepository) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.materialRepository = materialRepository;
        this.sobraRepository = sobraRepository;
    }

    @Transactional(readOnly = true)
    public List<AlertaSaldo> listar() {
        Map<Long, Long> saldos = new HashMap<>();
        for (SaldoMaterial saldo : movimentacaoRepository.calcularSaldos()) {
            saldos.put(saldo.getMaterialId(), saldo.getSaldo() == null ? 0L : saldo.getSaldo());
        }
        // Somente sobras ainda não devolvidas entram aqui. Depois da devolução,
        // a movimentação de estoque passa a compor o saldo normal.
        for (SaldoSobra sobra : sobraRepository.somarSobrasDisponiveis()) {
            saldos.merge(sobra.getMaterialId(), sobra.getQuantidade() == null ? 0L : sobra.getQuantidade(), Long::sum);
        }

        // Solicitações antigas, sem vínculo com o catálogo, são ligadas pelo
        // nome, como no recebimento.
        Map<String, MaterialCatalogo> materiaisPorNome = new HashMap<>();
        for (MaterialCatalogo material : materialRepository.findAll()) {
            materiaisPorNome.putIfAbsent(EstoqueService.normalizar(material.getNome()), material);
        }

        List<AlertaSaldo> alertas = new ArrayList<>();

        for (Solicitacao solicitacao : solicitacaoRepository.findAll()) {
            if (!antesDaCompra(solicitacao.getStatus())) {
                continue;
            }

            MaterialCatalogo material = solicitacao.getMaterialCatalogo() != null
                    ? solicitacao.getMaterialCatalogo()
                    : materiaisPorNome.get(EstoqueService.normalizar(solicitacao.getMaterial()));

            if (material == null) {
                continue;
            }

            long saldo = saldos.getOrDefault(material.getId(), 0L);

            if (saldo <= 0) {
                continue;
            }

            int quantidade = solicitacao.getQuantidade() == null ? 0 : solicitacao.getQuantidade();

            alertas.add(new AlertaSaldo(
                    solicitacao.getId(),
                    material.getId(),
                    material.getNome(),
                    saldo,
                    material.getUnidadeMedida(),
                    quantidade,
                    saldo >= quantidade));
        }

        alertas.sort(Comparator.comparing(AlertaSaldo::solicitacaoId));
        return alertas;
    }

    private boolean antesDaCompra(String status) {
        try {
            return ANTES_DA_COMPRA.contains(StatusSolicitacao.deTexto(status));
        } catch (IllegalArgumentException erro) {
            return false;
        }
    }
}
