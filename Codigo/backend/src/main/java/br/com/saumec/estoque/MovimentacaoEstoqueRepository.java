package br.com.saumec.estoque;

import java.util.Collection;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    // Uma linha por material: entradas e devoluções menos baixas e a data da ultima movimentacao.
    // A conta e feita pelo banco, sem trazer todas as movimentacoes para o Java.
    @Query("""
            select m.material.id as materialId,
                   sum(case when m.tipo = 'Baixa' then -m.quantidade else m.quantidade end) as saldo,
                   max(m.dataMovimentacao) as ultimaMovimentacao
            from MovimentacaoEstoque m
            group by m.material.id
            """)
    List<SaldoMaterial> calcularSaldos();

    @Query("""
            select coalesce(sum(case when m.tipo = 'Baixa' then -m.quantidade else m.quantidade end), 0)
            from MovimentacaoEstoque m
            where m.material.id = :materialId
            """)
    Long calcularSaldo(@Param("materialId") Long materialId);

    boolean existsByMaterialId(Long materialId);

    interface SaldoMaterial {

        Long getMaterialId();

        Long getSaldo();

        LocalDate getUltimaMovimentacao();

    }

    // Baixas registradas para os Projetos/OS informados (consumo por projeto, T3).
    List<MovimentacaoEstoque> findByTipoAndProjetoOsIdIn(String tipo, Collection<Long> projetoOsIds);
}
