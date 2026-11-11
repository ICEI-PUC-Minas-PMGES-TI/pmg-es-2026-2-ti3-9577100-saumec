package br.com.saumec.recebimento;

import br.com.saumec.compra.Compra;
import br.com.saumec.usuario.Usuario;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

/**
 * Divergência encontrada na conferência de um recebimento (quantidade,
 * item incorreto ou avaria). Fica gravada mesmo quando a compra continua
 * pendente, para o almoxarifado e o comprador saberem o que aconteceu.
 */
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DivergenciaRecebimento {

    public static final int TAMANHO_DESCRICAO = 1500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Não vai no JSON: a compra inteira traria solicitação, fornecedor e
    // solicitante junto. A tela já sabe de qual compra pediu as divergências.
    @ManyToOne(optional = false)
    @JoinColumn(name = "compra_id", nullable = false)
    @JsonIgnore
    private Compra compra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDivergencia tipo;

    @Column(nullable = false)
    private Integer quantidadePedida;

    @Column(nullable = false)
    private Integer quantidadeRecebida;

    @Column(nullable = false, length = TAMANHO_DESCRICAO)
    private String descricao;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    // Usuário logado que conferiu. Fica vazio só quando o recebimento é
    // confirmado fora de uma requisição (testes e tarefas internas).
    @ManyToOne
    @JoinColumn(name = "responsavel_id")
    @JsonIgnore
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

    public Long getCompraId() {
        return compra == null ? null : compra.getId();
    }

    /** Texto do tipo para a tela (ex.: "Quantidade incorreta"). */
    public String getTipoDescricao() {
        return tipo == null ? null : tipo.getDescricao();
    }

    /** Nome de quem conferiu, sem expor o restante do usuário. */
    public String getResponsavelNome() {
        return responsavel == null ? "Sistema" : responsavel.getNome();
    }
}
