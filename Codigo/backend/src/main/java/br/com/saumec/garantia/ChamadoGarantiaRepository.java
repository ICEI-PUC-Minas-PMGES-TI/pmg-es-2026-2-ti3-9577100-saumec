package br.com.saumec.garantia;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface ChamadoGarantiaRepository extends JpaRepository<ChamadoGarantia, Long> {

    @EntityGraph(attributePaths = "projeto")
    List<ChamadoGarantia> findAllByOrderByIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ChamadoGarantia> findChamadoById(Long id);
}
