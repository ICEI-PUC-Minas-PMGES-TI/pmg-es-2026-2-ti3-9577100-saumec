package br.com.saumec.notificacao;

import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.usuario.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/**
 * Aviso de nova solicitação para os compradores (RF23/T7).
 *
 * A notificação é única para todos os compradores: depois de lida por um
 * deles, deixa de aparecer para os demais (RN18).
 */
@Entity
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitacao_id", nullable = false)
    private Solicitacao solicitacao;

    @Column(nullable = false, length = 300)
    private String mensagem;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    private boolean lida;

    @ManyToOne
    @JoinColumn(name = "lida_por_id")
    private Usuario lidaPor;

    private LocalDateTime lidaEm;

    public Long getId() { return id; }
    public Solicitacao getSolicitacao() { return solicitacao; }
    public void setSolicitacao(Solicitacao solicitacao) { this.solicitacao = solicitacao; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    public boolean isLida() { return lida; }
    public void setLida(boolean lida) { this.lida = lida; }
    public Usuario getLidaPor() { return lidaPor; }
    public void setLidaPor(Usuario lidaPor) { this.lidaPor = lidaPor; }
    public LocalDateTime getLidaEm() { return lidaEm; }
    public void setLidaEm(LocalDateTime lidaEm) { this.lidaEm = lidaEm; }
}
