package br.com.saumec.sobra;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import java.time.LocalDate;

/**
 * Material que sobrou de um Projeto/OS. Registrar a sobra não mexe no estoque;
 * só a devolução gera a movimentação que soma ao saldo.
 */
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SobraMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialCatalogo material;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projeto_os_id", nullable = false)
    private ProjetoOs projetoOs;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(length = 1000)
    private String observacao;

    @Column(nullable = false)
    private LocalDate dataRegistro;

    @Column(nullable = false)
    private boolean devolvida;

    private LocalDate dataDevolucao;

    @ManyToOne
    @JoinColumn(name = "responsavel_id")
    @JsonIgnore
    private Usuario responsavel;

    // Impede que duas devoluções simultâneas da mesma sobra somem duas vezes no estoque.
    @Version
    @JsonIgnore
    private Long versao;

    public Long getId() { return id; }
    public MaterialCatalogo getMaterial() { return material; }
    public void setMaterial(MaterialCatalogo material) { this.material = material; }
    public ProjetoOs getProjetoOs() { return projetoOs; }
    public void setProjetoOs(ProjetoOs projetoOs) { this.projetoOs = projetoOs; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public LocalDate getDataRegistro() { return dataRegistro; }
    public void setDataRegistro(LocalDate dataRegistro) { this.dataRegistro = dataRegistro; }
    public boolean isDevolvida() { return devolvida; }
    public void setDevolvida(boolean devolvida) { this.devolvida = devolvida; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDate dataDevolucao) { this.dataDevolucao = dataDevolucao; }
    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }

    /** Nome de quem registrou, para a tela. */
    public String getResponsavelNome() {
        return responsavel == null ? null : responsavel.getNome();
    }
}
