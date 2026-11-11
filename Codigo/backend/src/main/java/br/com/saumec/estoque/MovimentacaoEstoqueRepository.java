package br.com.saumec.estoque;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    boolean existsByMaterialId(Long materialId);

    interface SaldoMaterial {

        Long getMaterialId();

        Long getSaldo();

        LocalDate getUltimaMovimentacao();

    }

}
