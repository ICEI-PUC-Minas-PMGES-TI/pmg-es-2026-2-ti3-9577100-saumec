// package br.com.saumec.grupo;

// import org.springframework.data.jpa.repository.JpaRepository;

// public interface GrupoRepository extends JpaRepository<Grupo, Long> {
// }


package br.com.saumec.grupo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}