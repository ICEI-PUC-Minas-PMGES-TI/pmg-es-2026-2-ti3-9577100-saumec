package br.com.saumec.solicitacao;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;

/**
 * A cotacao aprovada da solicitacao. As cotacoes recebidas de cada
 * fornecedor ficam em PropostaFornecedor; ao aprovar uma delas, os dados
 * sao copiados para ca e usados no registro da compra.
 */
@Embeddable
public class Cotacao {

    @Column(name = "cotacao_fornecedor_id")
    private Long fornecedorId;

    private String fornecedor;

    private Double valor;

    private Integer prazoEntrega;

    @Column(name = "cotacao_observacao")
    private String observacao;

    private String condicaoPagamento;

    private LocalDate dataAprovacao;

    public Long getFornecedorId() {
        return fornecedorId;
    }

    public void setFornecedorId(Long fornecedorId) {
        this.fornecedorId = fornecedorId;
    }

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

    public String getCondicaoPagamento() {
        return condicaoPagamento;
    }

    public void setCondicaoPagamento(String condicaoPagamento) {
        this.condicaoPagamento = condicaoPagamento;
    }

    public LocalDate getDataAprovacao() {
        return dataAprovacao;
    }

    public void setDataAprovacao(LocalDate dataAprovacao) {
        this.dataAprovacao = dataAprovacao;
    }

}
