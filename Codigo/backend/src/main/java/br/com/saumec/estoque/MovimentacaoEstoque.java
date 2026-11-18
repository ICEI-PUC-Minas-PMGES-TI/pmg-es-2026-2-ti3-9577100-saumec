package br.com.saumec.estoque;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.projeto.ProjetoOs;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

/**
 * Cada entrada, devolucao ou baixa de um material do catalogo.
 *
 * O saldo do estoque nunca e digitado: ele e a soma das entradas e
 * devolucoes menos a soma das baixas deste material.
 *
 * Tipos usados: "Entrada" (recebimento confirmado na T5), "Devolução"
 * (sobra de Projeto/OS devolvida ao estoque) e "Baixa".
 */
@Entity
public class MovimentacaoEstoque {

    public static final String ENTRADA = "Entrada";

    public static final String BAIXA = "Baixa";

    public static final String DEVOLUCAO = "Devolução";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialCatalogo material;

    @ManyToOne
    @JoinColumn(name = "projeto_os_id")
    private ProjetoOs projetoOs;

    private String tipo;

    private Integer quantidade;

    private LocalDate dataMovimentacao;

    private String observacao;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MaterialCatalogo getMaterial() {
        return material;
    }

    public void setMaterial(MaterialCatalogo material) {
        this.material = material;
    }

    public ProjetoOs getProjetoOs() {
        return projetoOs;
    }

    public void setProjetoOs(ProjetoOs projetoOs) {
        this.projetoOs = projetoOs;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDate getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDate dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

}
