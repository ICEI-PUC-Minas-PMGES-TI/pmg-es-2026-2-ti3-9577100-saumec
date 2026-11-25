package br.com.saumec.orcamento;

import br.com.saumec.projeto.ProjetoOs;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.math.BigDecimal;
import java.time.LocalDate;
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

    private LocalDateTime etapaAtualizadaEm;

    // Colunas opcionais para permitir a atualização de bancos já existentes.
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private DesfechoOrcamento desfecho = DesfechoOrcamento.EM_NEGOCIACAO;

    @Column(length = 1000)
    private String motivoPerda;

    // Campos preenchidos no Kanban, cada um na sua etapa.
    // Venda
    @Column(length = 60)
    private String numeroContrato;

    @Column(precision = 12, scale = 2)
    private BigDecimal valorVenda;

    private LocalDate dataEntregaAcordada;

    // Projeto
    @ManyToOne
    @JoinColumn(name = "projeto_os_id")
    private ProjetoOs projetoOs;

    // Entrega
    private LocalDate dataEntregaEfetiva;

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

    public LocalDateTime getEtapaAtualizadaEm() {
        return etapaAtualizadaEm;
    }

    public void setEtapaAtualizadaEm(LocalDateTime etapaAtualizadaEm) {
        this.etapaAtualizadaEm = etapaAtualizadaEm;
    }

    public DesfechoOrcamento getDesfecho() {
        if (desfecho != null) {
            return desfecho;
        }

        // Registros anteriores ao RF16 já representam uma venda se avançaram.
        return "Orçamento".equalsIgnoreCase(etapa)
                ? DesfechoOrcamento.EM_NEGOCIACAO
                : DesfechoOrcamento.GANHO;
    }

    public String getMotivoPerda() {
        return motivoPerda;
    }

    void registrarDesfecho(DesfechoOrcamento desfecho, String motivoPerda) {
        this.desfecho = desfecho;
        this.motivoPerda = motivoPerda;
    }

    public String getNumeroContrato() {
        return numeroContrato;
    }

    public void setNumeroContrato(String numeroContrato) {
        this.numeroContrato = numeroContrato;
    }

    public BigDecimal getValorVenda() {
        return valorVenda;
    }

    public void setValorVenda(BigDecimal valorVenda) {
        this.valorVenda = valorVenda;
    }

    public LocalDate getDataEntregaAcordada() {
        return dataEntregaAcordada;
    }

    public void setDataEntregaAcordada(LocalDate dataEntregaAcordada) {
        this.dataEntregaAcordada = dataEntregaAcordada;
    }

    public ProjetoOs getProjetoOs() {
        return projetoOs;
    }

    public void setProjetoOs(ProjetoOs projetoOs) {
        this.projetoOs = projetoOs;
    }

    public LocalDate getDataEntregaEfetiva() {
        return dataEntregaEfetiva;
    }

    public void setDataEntregaEfetiva(LocalDate dataEntregaEfetiva) {
        this.dataEntregaEfetiva = dataEntregaEfetiva;
    }

    public List<MaterialOrcamentoPrevisto> getMateriaisPrevistos() {
        return materiaisPrevistos;
    }
}
