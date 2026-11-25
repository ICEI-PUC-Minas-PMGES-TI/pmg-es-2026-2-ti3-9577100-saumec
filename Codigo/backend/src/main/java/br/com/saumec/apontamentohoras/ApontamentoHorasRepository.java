package br.com.saumec.apontamentohoras;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApontamentoHorasRepository extends JpaRepository<ApontamentoHoras, Long> {
    List<ApontamentoHoras> findAllByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);
}
