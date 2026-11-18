package br.com.saumec.materialcatalogo;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaterialCatalogoRepository extends JpaRepository<MaterialCatalogo, Long> {

    List<MaterialCatalogo> findAllByOrderByNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select material from MaterialCatalogo material where material.id = :id")
    Optional<MaterialCatalogo> buscarPorIdComBloqueio(@Param("id") Long id);

}
