package br.com.saumec.garantia;

import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.usuario.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ChamadoGarantia {
    public enum Situacao { ABERTO, EM_ATENDIMENTO, ENCERRADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_os_id", nullable = false)
    private ProjetoOs projeto;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Situacao situacao;

    @Column(nullable = false)
    private Long abertoPorId;

    @Column(nullable = false)
    private String abertoPorNome;

    @Column(nullable = false)
    private LocalDateTime abertoEm;

    private Long responsavelId;
    private String responsavelNome;

    @Column(length = 2000)
    private String solucao;

    private LocalDateTime encerradoEm;

    protected ChamadoGarantia() {}

    ChamadoGarantia(ProjetoOs projeto, String descricao, Usuario autor) {
        this.projeto = projeto;
        this.descricao = descricao;
        this.situacao = Situacao.ABERTO;
        this.abertoPorId = autor.getId();
        this.abertoPorNome = autor.getNome();
        this.abertoEm = LocalDateTime.now();
    }

    void assumir(Usuario responsavel) {
        this.responsavelId = responsavel.getId();
        this.responsavelNome = responsavel.getNome();
        this.situacao = Situacao.EM_ATENDIMENTO;
    }

    void encerrar(String solucao) {
        this.solucao = solucao;
        this.encerradoEm = LocalDateTime.now();
        this.situacao = Situacao.ENCERRADO;
    }

    public Long getId() { return id; }
    public ProjetoOs getProjeto() { return projeto; }
    public String getDescricao() { return descricao; }
    public Situacao getSituacao() { return situacao; }
    public Long getAbertoPorId() { return abertoPorId; }
    public String getAbertoPorNome() { return abertoPorNome; }
    public LocalDateTime getAbertoEm() { return abertoEm; }
    public Long getResponsavelId() { return responsavelId; }
    public String getResponsavelNome() { return responsavelNome; }
    public String getSolucao() { return solucao; }
    public LocalDateTime getEncerradoEm() { return encerradoEm; }
}
