package br.com.saumec.notificacao;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    // Não lidas, da mais recente para a mais antiga.
    @EntityGraph(attributePaths = {"solicitacao", "solicitacao.solicitante"})
    List<Notificacao> findByLidaFalseOrderByDataCriacaoDescIdDesc();

    List<Notificacao> findBySolicitacaoId(Long solicitacaoId);
}
