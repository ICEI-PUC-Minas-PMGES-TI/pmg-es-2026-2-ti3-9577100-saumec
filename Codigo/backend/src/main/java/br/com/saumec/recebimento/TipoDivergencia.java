package br.com.saumec.recebimento;

public enum TipoDivergencia {

    QUANTIDADE_INCORRETA("Quantidade incorreta"),
    ITEM_INCORRETO("Item incorreto"),
    AVARIA("Avaria");

    private final String descricao;

    TipoDivergencia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
