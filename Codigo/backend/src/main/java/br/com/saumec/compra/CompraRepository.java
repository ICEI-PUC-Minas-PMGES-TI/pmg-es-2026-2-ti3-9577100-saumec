package br.com.saumec.compra;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    boolean existsBySolicitacaoId(Long solicitacaoId);

    boolean existsByFornecedorId(Long fornecedorId);

    List<Compra> findBySolicitacaoStatusOrderByPrevisaoEntregaAsc(String status);

    // Compras com valor unitário final, usadas no custo dos materiais (T4).
    List<Compra> findByValorUnitarioFinalNotNull();
}
