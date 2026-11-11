package br.com.saumec.recebimento;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DivergenciaRecebimentoRepository extends JpaRepository<DivergenciaRecebimento, Long> {

    // Mais recente primeiro; o id desempata registros do mesmo instante.
    // "Compra_Id" com sublinhado: a entidade tambem tem getCompraId() para o JSON.
    List<DivergenciaRecebimento> findByCompra_IdOrderByDataHoraDescIdDesc(Long compraId);

}
