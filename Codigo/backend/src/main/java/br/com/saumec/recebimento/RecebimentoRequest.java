package br.com.saumec.recebimento;

public class RecebimentoRequest {

    private Integer quantidadeRecebida;

    private String observacao;

    private TipoDivergencia tipo;

    private String descricaoDivergencia;

    public Integer getQuantidadeRecebida() {
        return quantidadeRecebida;
    }

    public void setQuantidadeRecebida(Integer quantidadeRecebida) {
        this.quantidadeRecebida = quantidadeRecebida;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public TipoDivergencia getTipo() {
        return tipo;
    }

    public void setTipo(TipoDivergencia tipo) {
        this.tipo = tipo;
    }

    public String getDescricaoDivergencia() {
        return descricaoDivergencia;
    }

    public void setDescricaoDivergencia(String descricaoDivergencia) {
        this.descricaoDivergencia = descricaoDivergencia;
    }

}
