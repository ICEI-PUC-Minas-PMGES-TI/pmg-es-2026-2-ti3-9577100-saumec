package br.com.saumec.estoque;

import java.util.List;

/**
 * Uma pagina da consulta de estoque. O React recebe so os itens
 * da pagina pedida, nunca a lista inteira de materiais.
 */
public class PaginaEstoque {

    private final List<SaldoEstoque> itens;

    private final int total;

    private final int pagina;

    private final int totalPaginas;

    public PaginaEstoque(List<SaldoEstoque> itens, int total, int pagina, int totalPaginas) {
        this.itens = itens;
        this.total = total;
        this.pagina = pagina;
        this.totalPaginas = totalPaginas;
    }

    public List<SaldoEstoque> getItens() {
        return itens;
    }

    public int getTotal() {
        return total;
    }

    public int getPagina() {
        return pagina;
    }

    public int getTotalPaginas() {
        return totalPaginas;
    }

}
