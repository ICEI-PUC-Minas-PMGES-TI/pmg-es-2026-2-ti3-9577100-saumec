package br.com.saumec.recebimento;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DivergenciaRecebimentoRepository extends JpaRepository<DivergenciaRecebimento, Long> {
    List<DivergenciaRecebimento> findByCompraIdOrderByDataHoraDesc(Long compraId);
}
