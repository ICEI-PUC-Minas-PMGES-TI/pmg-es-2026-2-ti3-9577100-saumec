package br.com.saumec.indicadores;

import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.solicitacao.StatusSolicitacao;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * RF42 (T7): indicadores de compras para o gestor. Só leitura; nada é gravado.
 *
 * Pendente: solicitação ainda não atendida (não Entregue, Recebido,
 * Finalizado ou Cancelado). Atrasado: pendente com a data de necessidade
 * já vencida. Prazo médio: dias entre a solicitação e o recebimento da compra.
 */
@Service
public class IndicadoresComprasService {

    private static final Set<StatusSolicitacao> ENCERRADOS = EnumSet.of(
            StatusSolicitacao.RECEBIDO,
            StatusSolicitacao.ENTREGUE,
            StatusSolicitacao.FINALIZADO,
            StatusSolicitacao.CANCELADO);

    private final SolicitacaoRepository solicitacaoRepository;
    private final CompraRepository compraRepository;

    public IndicadoresComprasService(
            SolicitacaoRepository solicitacaoRepository,
            CompraRepository compraRepository) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.compraRepository = compraRepository;
    }

    public record ItemAtrasado(
            Long solicitacaoId,
            String material,
            String projetoOs,
            LocalDate prazoDesejado,
            long diasAtraso,
            String status) {
    }

    public record Indicadores(
            long itensPendentes,
            long itensAtrasados,
            Double prazoMedioDias,
            long comprasRecebidas,
            List<ItemAtrasado> atrasados,
            LocalDate dataReferencia) {
    }

    @Transactional(readOnly = true)
    public Indicadores calcular(LocalDate dataInicial, LocalDate dataFinal, Long projetoOsId) {
        if (dataInicial != null && dataFinal != null && dataInicial.isAfter(dataFinal)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }

        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));

        List<Solicitacao> consideradas = new ArrayList<>();
        for (Solicitacao solicitacao : solicitacaoRepository.findAll()) {
            if (noPeriodo(solicitacao, dataInicial, dataFinal) && doProjeto(solicitacao, projetoOsId)) {
                consideradas.add(solicitacao);
            }
        }

        long pendentes = 0;
        List<ItemAtrasado> atrasados = new ArrayList<>();

        for (Solicitacao solicitacao : consideradas) {
            if (!pendente(solicitacao.getStatus())) {
                continue;
            }

            pendentes++;

            LocalDate prazo = solicitacao.getDataNecessidade();
            if (prazo != null && prazo.isBefore(hoje)) {
                atrasados.add(new ItemAtrasado(
                        solicitacao.getId(),
                        solicitacao.getMaterial(),
                        projetoOuSetor(solicitacao),
                        prazo,
                        ChronoUnit.DAYS.between(prazo, hoje),
                        solicitacao.getStatus()));
            }
        }

        atrasados.sort(Comparator.comparingLong(ItemAtrasado::diasAtraso).reversed()
                .thenComparing(ItemAtrasado::solicitacaoId));

        Set<Long> idsConsiderados = new HashSet<>();
        consideradas.forEach(solicitacao -> idsConsiderados.add(solicitacao.getId()));

        long somaDias = 0;
        long recebidas = 0;

        for (Compra compra : compraRepository.findAll()) {
            Solicitacao solicitacao = compra.getSolicitacao();

            if (solicitacao == null
                    || !idsConsiderados.contains(solicitacao.getId())
                    || compra.getDataRecebimento() == null
                    || solicitacao.getDataSolicitacao() == null) {
                continue;
            }

            somaDias += Math.max(0, ChronoUnit.DAYS.between(
                    solicitacao.getDataSolicitacao(), compra.getDataRecebimento()));
            recebidas++;
        }

        Double prazoMedio = recebidas == 0
                ? null
                : Math.round(somaDias * 10.0 / recebidas) / 10.0;

        return new Indicadores(pendentes, atrasados.size(), prazoMedio, recebidas, atrasados, hoje);
    }

    private boolean noPeriodo(Solicitacao solicitacao, LocalDate inicio, LocalDate fim) {
        if (inicio == null && fim == null) {
            return true;
        }

        LocalDate data = solicitacao.getDataSolicitacao();

        return data != null
                && (inicio == null || !data.isBefore(inicio))
                && (fim == null || !data.isAfter(fim));
    }

    private boolean doProjeto(Solicitacao solicitacao, Long projetoOsId) {
        return projetoOsId == null
                || (solicitacao.getProjetoOs() != null
                        && projetoOsId.equals(solicitacao.getProjetoOs().getId()));
    }

    private boolean pendente(String status) {
        try {
            return !ENCERRADOS.contains(StatusSolicitacao.deTexto(status));
        } catch (IllegalArgumentException erro) {
            // Status fora da lista conhecida conta como ainda não atendido.
            return true;
        }
    }

    private String projetoOuSetor(Solicitacao solicitacao) {
        if (solicitacao.getProjetoOs() != null) {
            return solicitacao.getProjetoOs().getCodigo();
        }

        return solicitacao.getSetorProjeto();
    }
}
