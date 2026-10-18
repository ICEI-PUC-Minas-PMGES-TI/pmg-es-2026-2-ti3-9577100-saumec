package br.com.saumec.prazo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PrazoInternoRepository extends JpaRepository<PrazoInterno, Long> {
    List<PrazoInterno> findByProjetoOsIdOrderBySetorAsc(Long projetoId);
}
