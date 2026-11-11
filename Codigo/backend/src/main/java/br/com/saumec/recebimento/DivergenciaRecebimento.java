package br.com.saumec.recebimento;

import br.com.saumec.compra.Compra;
import br.com.saumec.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DivergenciaRecebimento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "compra_id", nullable = false)
    private Compra compra;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TipoDivergencia tipo;
    @Column(nullable = false)
    private Integer quantidadePedida;
    @Column(nullable = false)
    private Integer quantidadeRecebida;
    @Column(nullable = false, length = 1500)
    private String descricao;
    @Column(nullable = false)
    private LocalDateTime dataHora;
    @ManyToOne(optional = false) @JoinColumn(name = "responsavel_id", nullable = false)
    private Usuario responsavel;

    public Long getId() { return id; }
    public Compra getCompra() { return compra; }
    public void setCompra(Compra compra) { this.compra = compra; }
    public TipoDivergencia getTipo() { return tipo; }
    public void setTipo(TipoDivergencia tipo) { this.tipo = tipo; }
    public Integer getQuantidadePedida() { return quantidadePedida; }
    public void setQuantidadePedida(Integer quantidadePedida) { this.quantidadePedida = quantidadePedida; }
    public Integer getQuantidadeRecebida() { return quantidadeRecebida; }
    public void setQuantidadeRecebida(Integer quantidadeRecebida) { this.quantidadeRecebida = quantidadeRecebida; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }
}
