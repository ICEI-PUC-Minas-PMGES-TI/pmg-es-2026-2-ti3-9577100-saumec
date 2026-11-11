package br.com.saumec.sobra;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SobraMaterialRepository extends JpaRepository<SobraMaterial, Long> {

    List<SobraMaterial> findAllByOrderByDataRegistroDescIdDesc();

    // Quantidade ainda não devolvida de cada material (usada no alerta de saldo).
    @Query("""
            select s.material.id as materialId, sum(s.quantidade) as quantidade
            from SobraMaterial s
            where s.devolvida = false
            group by s.material.id
            """)
    List<SaldoSobra> somarSobrasDisponiveis();

    interface SaldoSobra {

        Long getMaterialId();

        Long getQuantidade();

    }
}
