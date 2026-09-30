package br.com.saumec.materialcatalogo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialCatalogoRepository extends JpaRepository<MaterialCatalogo, Long> {

    List<MaterialCatalogo> findAllByOrderByNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

}
