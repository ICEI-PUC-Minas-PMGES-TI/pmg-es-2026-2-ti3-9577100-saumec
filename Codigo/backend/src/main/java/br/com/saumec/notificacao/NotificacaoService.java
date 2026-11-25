package br.com.saumec.notificacao;

import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.usuario.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Notificações de novas solicitações para os compradores (RF23/T7, UC43 e UC44). */
@Service
public class NotificacaoService {

    private final NotificacaoRepository repository;

    public NotificacaoService(NotificacaoRepository repository) {
        this.repository = repository;
    }

    public record NotificacaoResponse(Long id, Long solicitacaoId, String material, String solicitante,
            LocalDate dataSolicitacao, LocalDateTime criadaEm, String mensagem) {

        static NotificacaoResponse de(Notificacao n) {
            Solicitacao s = n.getSolicitacao();
            return new NotificacaoResponse(n.getId(), s.getId(), s.getMaterial(),
                    s.getSolicitante() == null ? null : s.getSolicitante().getNome(),
                    s.getDataSolicitacao(), n.getDataCriacao(), n.getMensagem());
        }
    }

    /**
     * UC43: chamado no envio da solicitação, na mesma transação. Se a
     * notificação não for gravada, o envio da solicitação também é desfeito.
     */
    @Transactional
    public Notificacao notificarNovaSolicitacao(Solicitacao solicitacao) {
        Notificacao notificacao = new Notificacao();
        notificacao.setSolicitacao(solicitacao);
        String solicitante = solicitacao.getSolicitante() == null ? "" : " de " + solicitacao.getSolicitante().getNome();
        notificacao.setMensagem("Nova solicitação #" + String.format("%03d", solicitacao.getId())
                + " · " + solicitacao.getMaterial() + solicitante);
        notificacao.setDataCriacao(LocalDateTime.now());
        notificacao.setLida(false);
        return repository.save(notificacao);
    }

    /** UC44: notificações ainda não lidas por nenhum comprador (RN18). */
    @Transactional(readOnly = true)
    public List<NotificacaoResponse> listarNaoLidas() {
        return repository.findByLidaFalseOrderByDataCriacaoDescIdDesc().stream()
                .map(NotificacaoResponse::de)
                .toList();
    }

    /** Marca como lida e devolve a notificação, com a solicitação a abrir. */
    @Transactional
    public NotificacaoResponse marcarComoLida(Long id, Usuario usuario) {
        Notificacao notificacao = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Notificação não encontrada."));
        // Se outro comprador já leu, mantém quem leu primeiro.
        if (!notificacao.isLida()) {
            marcar(notificacao, usuario);
        }
        return NotificacaoResponse.de(notificacao);
    }

    /** UC44 FA1: marca como lidas todas as notificações ainda não lidas. */
    @Transactional
    public int marcarTodasComoLidas(Usuario usuario) {
        List<Notificacao> naoLidas = repository.findByLidaFalseOrderByDataCriacaoDescIdDesc();
        naoLidas.forEach(n -> marcar(n, usuario));
        return naoLidas.size();
    }

    private static void marcar(Notificacao notificacao, Usuario usuario) {
        notificacao.setLida(true);
        notificacao.setLidaPor(usuario);
        notificacao.setLidaEm(LocalDateTime.now());
    }
}
