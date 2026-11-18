package br.com.saumec.projeto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface ProjetoOsRepository extends JpaRepository<ProjetoOs, Long> {
    Optional<ProjetoOs> findByCodigoIgnoreCase(String codigo);
    List<ProjetoOs> findByProjetoPaiId(Long projetoId);
    boolean existsByProjetoPaiIdAndAtivoTrue(Long projetoId);
    boolean existsByClienteId(Long clienteId);

    @Query("""
            select p from ProjetoOs p
            left join p.projetoPai pai
            where (:projetoId is null or p.id = :projetoId)
              and exists (
                select 1 from OrcamentoComercial o
                where o.dataEntregaEfetiva is not null
                  and (o.projetoOs.id = p.id or o.projetoOs.id = pai.id)
              )
            order by p.codigo
            """)
    List<ProjetoOs> buscarEntregues(@Param("projetoId") Long projetoId);
}
