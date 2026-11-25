package br.com.saumec.orcamento;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface OrcamentoComercialRepository extends JpaRepository<OrcamentoComercial, Long> {

    @EntityGraph(attributePaths = {"materiaisPrevistos", "materiaisPrevistos.materialCatalogo", "projetoOs"})
    List<OrcamentoComercial> findAllByOrderByCriadoEmDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OrcamentoComercial> findOneById(Long id);

    boolean existsByClienteId(Long clienteId);

    List<OrcamentoComercial> findByProjetoOsIdIn(Collection<Long> projetoOsIds);
}
