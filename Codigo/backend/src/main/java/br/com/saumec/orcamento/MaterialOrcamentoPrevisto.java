package br.com.saumec.orcamento;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class MaterialOrcamentoPrevisto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "orcamento_comercial_id", nullable = false)
    @JsonIgnore
    private OrcamentoComercial orcamento;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "material_catalogo_id", nullable = false)
    private MaterialCatalogo materialCatalogo;

    private Integer quantidade;

    public Long getId() {
        return id;
    }

    public OrcamentoComercial getOrcamento() {
        return orcamento;
    }

    public void setOrcamento(OrcamentoComercial orcamento) {
        this.orcamento = orcamento;
    }

    public MaterialCatalogo getMaterialCatalogo() {
        return materialCatalogo;
    }

    public void setMaterialCatalogo(MaterialCatalogo materialCatalogo) {
        this.materialCatalogo = materialCatalogo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
