package br.com.saumec.orcamento;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class OrcamentoComercial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long clienteId;

    @Column(nullable = false)
    private String clienteNome;

    private String clienteDocumento;

    private String clienteContato;

    @Column(nullable = false, length = 4000)
    private String levantamentoTecnico;

    @Column(nullable = false)
    private Integer prazoEstimadoDias;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precoEstimado;

    @Column(nullable = false)
    private String etapa = "Orçamento";

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    @OneToMany(mappedBy = "orcamento", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<MaterialOrcamentoPrevisto> materiaisPrevistos = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }

    public String getClienteDocumento() {
        return clienteDocumento;
    }

    public void setClienteDocumento(String clienteDocumento) {
        this.clienteDocumento = clienteDocumento;
    }

    public String getClienteContato() {
        return clienteContato;
    }

    public void setClienteContato(String clienteContato) {
        this.clienteContato = clienteContato;
    }

    public String getLevantamentoTecnico() {
        return levantamentoTecnico;
    }

    public void setLevantamentoTecnico(String levantamentoTecnico) {
        this.levantamentoTecnico = levantamentoTecnico;
    }

    public Integer getPrazoEstimadoDias() {
        return prazoEstimadoDias;
    }

    public void setPrazoEstimadoDias(Integer prazoEstimadoDias) {
        this.prazoEstimadoDias = prazoEstimadoDias;
    }

    public BigDecimal getPrecoEstimado() {
        return precoEstimado;
    }

    public void setPrecoEstimado(BigDecimal precoEstimado) {
        this.precoEstimado = precoEstimado;
    }

    public String getEtapa() {
        return etapa;
    }

    public void setEtapa(String etapa) {
        this.etapa = etapa;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public List<MaterialOrcamentoPrevisto> getMateriaisPrevistos() {
        return materiaisPrevistos;
    }
}
