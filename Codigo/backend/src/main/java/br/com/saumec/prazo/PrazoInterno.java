package br.com.saumec.prazo;
import br.com.saumec.projeto.ProjetoOs;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"projeto_os_id", "setor"}))
public class PrazoInterno {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "projeto_os_id", nullable = false)
    private ProjetoOs projetoOs;
    @Column(nullable = false, length = 100)
    private String setor;
    @Column(nullable = false)
    private LocalDate prazo;

    public Long getId() { return id; }
    public ProjetoOs getProjetoOs() { return projetoOs; }
    public void setProjetoOs(ProjetoOs projetoOs) { this.projetoOs = projetoOs; }
    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }
    public LocalDate getPrazo() { return prazo; }
    public void setPrazo(LocalDate prazo) { this.prazo = prazo; }
}
