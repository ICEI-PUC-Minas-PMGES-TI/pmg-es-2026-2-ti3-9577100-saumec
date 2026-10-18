package br.com.saumec.kanban;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MudancaEtapaRepository extends JpaRepository<MudancaEtapa, Long> {

    List<MudancaEtapa> findByOrcamentoIdOrderByDataHoraAsc(Long orcamentoId);

}
