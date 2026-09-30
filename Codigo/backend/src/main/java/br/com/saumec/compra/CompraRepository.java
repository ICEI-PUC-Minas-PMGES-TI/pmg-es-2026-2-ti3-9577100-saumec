package br.com.saumec.compra;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    boolean existsBySolicitacaoId(Long solicitacaoId);

    List<Compra> findBySolicitacaoStatusOrderByPrevisaoEntregaAsc(String status);

}
