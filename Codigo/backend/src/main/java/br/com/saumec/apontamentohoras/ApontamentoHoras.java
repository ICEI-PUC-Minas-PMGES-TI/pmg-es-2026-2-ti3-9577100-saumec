package br.com.saumec.apontamentohoras;

import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "apontamento_horas")
public class ApontamentoHoras {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projeto_os_id", nullable = false)
    private ProjetoOs projetoOs;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal horas;

    @Column(nullable = false, length = 500)
    private String atividade;

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public ProjetoOs getProjetoOs() { return projetoOs; }
    public void setProjetoOs(ProjetoOs projetoOs) { this.projetoOs = projetoOs; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public BigDecimal getHoras() { return horas; }
    public void setHoras(BigDecimal horas) { this.horas = horas; }
    public String getAtividade() { return atividade; }
    public void setAtividade(String atividade) { this.atividade = atividade; }
}
