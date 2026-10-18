package br.com.saumec.solicitacao;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.usuario.Usuario;
import br.com.saumec.projeto.ProjetoOs;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

@Entity
public class Solicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Material do catalogo escolhido na solicitacao. O campo "material"
    // guarda o nome para exibicao (e para as solicitacoes antigas).
    @ManyToOne
    @JoinColumn(name = "material_catalogo_id")
    private MaterialCatalogo materialCatalogo;

    private String material;

    private String descricao;

    private String categoria;

    @ManyToOne
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    // Opcional no banco para preservar registros da Sprint 1; obrigatório para novos pedidos.
    @ManyToOne
    @JoinColumn(name = "projeto_os_id")
    private ProjetoOs projetoOs;

    private String setorProjeto;

    public ProjetoOs getProjetoOs() { return projetoOs; }
    public void setProjetoOs(ProjetoOs projetoOs) { this.projetoOs = projetoOs; }

    private Integer quantidade;

    private String unidade;

    private String prioridade;

    private String status;

    private LocalDate dataSolicitacao;

    private LocalDate dataNecessidade;

    private String justificativa;

    private String observacao;

    private String anexo;

    @Embedded
    private Cotacao cotacao;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MaterialCatalogo getMaterialCatalogo() {
        return materialCatalogo;
    }

    public void setMaterialCatalogo(MaterialCatalogo materialCatalogo) {
        this.materialCatalogo = materialCatalogo;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Usuario getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }

    public String getSetorProjeto() {
        return setorProjeto;
    }

    public void setSetorProjeto(String setorProjeto) {
        this.setorProjeto = setorProjeto;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDate dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public LocalDate getDataNecessidade() {
        return dataNecessidade;
    }

    public void setDataNecessidade(LocalDate dataNecessidade) {
        this.dataNecessidade = dataNecessidade;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getAnexo() {
        return anexo;
    }

    public void setAnexo(String anexo) {
        this.anexo = anexo;
    }

    public Cotacao getCotacao() {
        return cotacao;
    }

    public void setCotacao(Cotacao cotacao) {
        this.cotacao = cotacao;
    }
}