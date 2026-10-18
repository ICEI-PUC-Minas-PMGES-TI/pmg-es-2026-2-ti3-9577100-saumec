package br.com.saumec.kanban;

import br.com.saumec.orcamento.OrcamentoComercial;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/** Registro de cada mudança de etapa do card: data, hora e responsável (RF12). */
@Entity
public class MudancaEtapa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "orcamento_comercial_id", nullable = false)
    @JsonIgnore
    private OrcamentoComercial orcamento;

    @Column(nullable = false)
    private String etapaAnterior;

    @Column(nullable = false)
    private String etapaNova;

    private Long responsavelId;

    @Column(nullable = false)
    private String responsavelNome;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    public Long getId() {
        return id;
    }

    public OrcamentoComercial getOrcamento() {
        return orcamento;
    }

    public void setOrcamento(OrcamentoComercial orcamento) {
        this.orcamento = orcamento;
    }

    public String getEtapaAnterior() {
        return etapaAnterior;
    }

    public void setEtapaAnterior(String etapaAnterior) {
        this.etapaAnterior = etapaAnterior;
    }

    public String getEtapaNova() {
        return etapaNova;
    }

    public void setEtapaNova(String etapaNova) {
        this.etapaNova = etapaNova;
    }

    public Long getResponsavelId() {
        return responsavelId;
    }

    public void setResponsavelId(Long responsavelId) {
        this.responsavelId = responsavelId;
    }

    public String getResponsavelNome() {
        return responsavelNome;
    }

    public void setResponsavelNome(String responsavelNome) {
        this.responsavelNome = responsavelNome;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
