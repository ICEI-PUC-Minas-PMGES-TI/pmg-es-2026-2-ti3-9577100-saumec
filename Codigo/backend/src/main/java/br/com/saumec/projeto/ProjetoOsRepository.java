package br.com.saumec.projeto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProjetoOsRepository extends JpaRepository<ProjetoOs, Long> {
    Optional<ProjetoOs> findByCodigoIgnoreCase(String codigo);
    List<ProjetoOs> findByProjetoPaiId(Long projetoId);
    boolean existsByProjetoPaiIdAndAtivoTrue(Long projetoId);
    boolean existsByClienteId(Long clienteId);
}
