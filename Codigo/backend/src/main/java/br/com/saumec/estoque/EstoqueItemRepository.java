package br.com.saumec.estoque;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstoqueItemRepository extends JpaRepository<EstoqueItem, Long> {

    Optional<EstoqueItem> findByMaterialIgnoreCaseAndUnidadeIgnoreCase(
            String material,
            String unidade
    );

}
