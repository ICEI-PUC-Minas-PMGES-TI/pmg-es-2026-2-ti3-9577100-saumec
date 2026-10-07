package br.com.saumec.cotacao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropostaFornecedorRepository extends JpaRepository<PropostaFornecedor, Long> {

    List<PropostaFornecedor> findBySolicitacao_IdOrderByValorUnitarioAsc(Long solicitacaoId);

    boolean existsByFornecedorId(Long fornecedorId);

}
