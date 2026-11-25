package br.com.saumec.listamateriais;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemListaMateriaisRepository extends JpaRepository<ItemListaMateriais, Long> {
    @EntityGraph(attributePaths = "materialCatalogo")
    List<ItemListaMateriais> findByProjetoOsIdOrderByIdAsc(Long projetoOsId);
    boolean existsByProjetoOsIdAndMaterialCatalogoId(Long projetoOsId, Long materialId);
    Optional<ItemListaMateriais> findByIdAndProjetoOsId(Long id, Long projetoOsId);

    @EntityGraph(attributePaths = "materialCatalogo")
    List<ItemListaMateriais> findByProjetoOsIdIn(Collection<Long> projetoOsIds);
}
