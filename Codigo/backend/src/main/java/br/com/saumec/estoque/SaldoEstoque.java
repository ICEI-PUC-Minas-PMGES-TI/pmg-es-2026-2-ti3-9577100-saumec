package br.com.saumec.estoque;

import java.time.LocalDate;

/**
 * Uma linha da tela Consulta de Estoque.
 */
public class SaldoEstoque {

    private final Long materialId;

    private final String material;

    private final String categoria;

    private final String unidade;

    private final Long saldo;

    private final LocalDate ultimaMovimentacao;

    public SaldoEstoque(
            Long materialId,
            String material,
            String categoria,
            String unidade,
            Long saldo,
            LocalDate ultimaMovimentacao
    ) {
        this.materialId = materialId;
        this.material = material;
        this.categoria = categoria;
        this.unidade = unidade;
        this.saldo = saldo;
        this.ultimaMovimentacao = ultimaMovimentacao;
    }

    public Long getMaterialId() {
        return materialId;
    }

    public String getMaterial() {
        return material;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getUnidade() {
        return unidade;
    }

    public Long getSaldo() {
        return saldo;
    }

    public LocalDate getUltimaMovimentacao() {
        return ultimaMovimentacao;
    }

}
