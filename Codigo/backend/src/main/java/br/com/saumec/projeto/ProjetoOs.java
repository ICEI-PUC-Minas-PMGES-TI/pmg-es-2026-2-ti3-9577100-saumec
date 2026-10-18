package br.com.saumec.projeto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;

/** Projeto do cliente ou ordem de serviço, compartilhado por T3, T5 e T7. */
@Entity
// Referências preguiçosas (orçamento, solicitação) chegam como proxy do Hibernate.
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ProjetoOs {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 60)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String nome;
    private boolean ativo = true;
    @Enumerated(EnumType.STRING)
    private TipoProjetoOs tipo = TipoProjetoOs.PROJETO;
    @ManyToOne
    @JoinColumn(name = "projeto_pai_id")
    private ProjetoOs projetoPai;
    // Cliente cadastrado (T1). Projetos antigos podem ter só o nome digitado.
    private Long clienteId;
    @Column(length = 150)
    private String clienteNome;
    @Column(length = 30)
    private String clienteDocumento;
    @Column(length = 2000)
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate prazoEntrega;

    public TipoProjetoOs getTipo() { return tipo == null ? TipoProjetoOs.PROJETO : tipo; }
    public void setTipo(TipoProjetoOs tipo) { this.tipo = tipo; }
    public ProjetoOs getProjetoPai() { return projetoPai; }
    public void setProjetoPai(ProjetoOs projetoPai) { this.projetoPai = projetoPai; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
    public String getClienteDocumento() { return clienteDocumento; }
    public void setClienteDocumento(String clienteDocumento) { this.clienteDocumento = clienteDocumento; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getPrazoEntrega() { return prazoEntrega; }
    public void setPrazoEntrega(LocalDate prazoEntrega) { this.prazoEntrega = prazoEntrega; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
