package br.com.saumec.orcamento;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrcamentoComercialRepository extends JpaRepository<OrcamentoComercial, Long> {

    @EntityGraph(attributePaths = {"materiaisPrevistos", "materiaisPrevistos.materialCatalogo", "projetoOs"})
    List<OrcamentoComercial> findAllByOrderByCriadoEmDesc();

    boolean existsByClienteId(Long clienteId);
}
