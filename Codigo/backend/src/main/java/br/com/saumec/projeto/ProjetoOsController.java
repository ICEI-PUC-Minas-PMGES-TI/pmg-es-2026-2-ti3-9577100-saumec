package br.com.saumec.projeto;

import br.com.saumec.prazo.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projetos-os")
public class ProjetoOsController {
    private final ProjetoOsService service;
    private final PrazoInternoService prazos;
    public ProjetoOsController(ProjetoOsService service, PrazoInternoService prazos) {
        this.service = service;
        this.prazos = prazos;
    }
    @GetMapping
    public List<ProjetoOs> listar() { return service.listar(); }
    @GetMapping("/{id}")
    public ProjetoOs buscar(@PathVariable Long id) { return service.buscar(id); }
    @PostMapping
    public ProjetoOs cadastrar(@RequestBody ProjetoOsRequest dados) { return service.cadastrar(dados); }
    @PutMapping("/{id}")
    public ProjetoOs atualizar(@PathVariable Long id, @RequestBody ProjetoOsRequest dados) { return service.atualizar(id, dados); }
    @GetMapping("/{id}/prazos")
    public List<PrazoInterno> listarPrazos(@PathVariable Long id) { return prazos.listar(id); }
    @PutMapping("/{id}/prazos")
    public List<PrazoInterno> salvarPrazos(@PathVariable Long id, @RequestBody List<PrazoInternoService.DadosPrazo> dados) {
        return prazos.salvar(id, dados);
    }
}
