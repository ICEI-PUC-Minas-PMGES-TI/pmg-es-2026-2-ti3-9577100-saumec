package br.com.saumec.solicitacao;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Cotacao {

    private String fornecedor;

    private Double valor;

    private Integer prazoEntrega;

    @Column(name = "cotacao_observacao")
    private String observacao;

    public String getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(String fornecedor) {
        this.fornecedor = fornecedor;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public Integer getPrazoEntrega() {
        return prazoEntrega;
    }

    public void setPrazoEntrega(Integer prazoEntrega) {
        this.prazoEntrega = prazoEntrega;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

}
