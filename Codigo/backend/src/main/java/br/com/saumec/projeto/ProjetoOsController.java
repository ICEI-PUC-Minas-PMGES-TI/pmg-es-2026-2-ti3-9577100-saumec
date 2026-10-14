package br.com.saumec.projeto;

import br.com.saumec.prazo.*;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projetos-os")
public class ProjetoOsController {
    private final ProjetoOsRepository repository;
    private final PrazoInternoService prazos;
    public ProjetoOsController(ProjetoOsRepository repository, PrazoInternoService prazos) {
        this.repository = repository;
        this.prazos = prazos;
    }
    @GetMapping
    public List<ProjetoOs> listar() { return repository.findAll(Sort.by("codigo")); }
    // Ponto mínimo de integração enquanto a tela de cadastro da T3 não está disponível.
    @PostMapping
    public ProjetoOs cadastrar(@RequestBody ProjetoOs dados) {
        if (dados.getCodigo() == null || dados.getCodigo().isBlank() || dados.getCodigo().trim().length() > 60
                || dados.getNome() == null || dados.getNome().isBlank() || dados.getNome().trim().length() > 150)
            throw new IllegalArgumentException("Informe código (até 60 caracteres) e nome (até 150 caracteres) do Projeto/OS.");
        dados.setId(null);
        dados.setCodigo(dados.getCodigo().trim());
        dados.setNome(dados.getNome().trim());
        return repository.save(dados);
    }
    @GetMapping("/{id}/prazos")
    public List<PrazoInterno> listarPrazos(@PathVariable Long id) { return prazos.listar(id); }
    @PutMapping("/{id}/prazos")
    public List<PrazoInterno> salvarPrazos(@PathVariable Long id, @RequestBody List<PrazoInternoService.DadosPrazo> dados) {
        return prazos.salvar(id, dados);
    }
}
