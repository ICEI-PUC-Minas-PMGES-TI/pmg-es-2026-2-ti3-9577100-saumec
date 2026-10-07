package br.com.saumec.solicitacao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {

    List<Solicitacao> findBySolicitanteId(Long solicitanteId);

    boolean existsByMaterialCatalogoId(Long materialId);

}