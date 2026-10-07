package br.com.saumec.compra;

import br.com.saumec.fornecedor.Fornecedor;
import br.com.saumec.solicitacao.Solicitacao;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import java.time.LocalDate;

@Entity
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroPedido;

    private LocalDate dataPedido;

    private String confirmacaoFornecedor;

    private Double valorUnitarioFinal;

    private Double valorTotal;

    private LocalDate previsaoEntrega;

    private String observacao;

    private String justificativaDivergencia;

    private Integer quantidadeRecebida;

    private LocalDate dataRecebimento;

    private String statusRecebimento;

    private String observacaoRecebimento;

    @OneToOne
    @JoinColumn(name = "solicitacao_id", unique = true)
    private Solicitacao solicitacao;

    // Fornecedor da cotacao aprovada (vazio nas compras antigas).
    @ManyToOne
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroPedido() {
        return numeroPedido;
    }

    public void setNumeroPedido(String numeroPedido) {
        this.numeroPedido = numeroPedido;
    }

    public LocalDate getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido;
    }

    public String getConfirmacaoFornecedor() {
        return confirmacaoFornecedor;
    }

    public void setConfirmacaoFornecedor(String confirmacaoFornecedor) {
        this.confirmacaoFornecedor = confirmacaoFornecedor;
    }

    public Double getValorUnitarioFinal() {
        return valorUnitarioFinal;
    }

    public void setValorUnitarioFinal(Double valorUnitarioFinal) {
        this.valorUnitarioFinal = valorUnitarioFinal;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public LocalDate getPrevisaoEntrega() {
        return previsaoEntrega;
    }

    public void setPrevisaoEntrega(LocalDate previsaoEntrega) {
        this.previsaoEntrega = previsaoEntrega;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getJustificativaDivergencia() {
        return justificativaDivergencia;
    }

    public void setJustificativaDivergencia(String justificativaDivergencia) {
        this.justificativaDivergencia = justificativaDivergencia;
    }

    public Integer getQuantidadeRecebida() {
        return quantidadeRecebida;
    }

    public void setQuantidadeRecebida(Integer quantidadeRecebida) {
        this.quantidadeRecebida = quantidadeRecebida;
    }

    public LocalDate getDataRecebimento() {
        return dataRecebimento;
    }

    public void setDataRecebimento(LocalDate dataRecebimento) {
        this.dataRecebimento = dataRecebimento;
    }

    public String getStatusRecebimento() {
        return statusRecebimento;
    }

    public void setStatusRecebimento(String statusRecebimento) {
        this.statusRecebimento = statusRecebimento;
    }

    public String getObservacaoRecebimento() {
        return observacaoRecebimento;
    }

    public void setObservacaoRecebimento(String observacaoRecebimento) {
        this.observacaoRecebimento = observacaoRecebimento;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public Solicitacao getSolicitacao() {
        return solicitacao;
    }

    public void setSolicitacao(Solicitacao solicitacao) {
        this.solicitacao = solicitacao;
    }

}
