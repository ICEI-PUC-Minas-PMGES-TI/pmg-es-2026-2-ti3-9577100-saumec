package br.com.saumec.listamateriais;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.projeto.ProjetoOs;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "item_lista_materiais",
        uniqueConstraints = @UniqueConstraint(name = "uk_lista_material_projeto", columnNames = {"projeto_os_id", "material_catalogo_id"}))
public class ItemListaMateriais {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_os_id", nullable = false)
    @JsonIgnore private ProjetoOs projetoOs;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "material_catalogo_id", nullable = false)
    private MaterialCatalogo materialCatalogo;
    @Column(nullable = false)
    private Integer quantidadePrevista;
    @Column(length = 500)
    private String observacao;

    public Long getId() { return id; }
    public ProjetoOs getProjetoOs() { return projetoOs; }
    public void setProjetoOs(ProjetoOs projetoOs) { this.projetoOs = projetoOs; }
    public MaterialCatalogo getMaterialCatalogo() { return materialCatalogo; }
    public void setMaterialCatalogo(MaterialCatalogo materialCatalogo) { this.materialCatalogo = materialCatalogo; }
    public Integer getQuantidadePrevista() { return quantidadePrevista; }
    public void setQuantidadePrevista(Integer quantidadePrevista) { this.quantidadePrevista = quantidadePrevista; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
