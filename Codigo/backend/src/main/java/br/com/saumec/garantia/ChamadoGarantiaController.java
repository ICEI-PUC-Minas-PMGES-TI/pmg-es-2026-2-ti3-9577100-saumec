package br.com.saumec.garantia;

import static br.com.saumec.comum.VerificadorDeAcesso.USUARIO_LOGADO;

import br.com.saumec.garantia.ChamadoGarantiaService.Chamado;
import br.com.saumec.garantia.ChamadoGarantiaService.ProjetoEntregue;
import br.com.saumec.usuario.Usuario;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chamados-garantia")
public class ChamadoGarantiaController {

    public record Abertura(Long projetoId, String descricao) {}
    public record Encerramento(String solucao) {}

    private final ChamadoGarantiaService service;

    public ChamadoGarantiaController(ChamadoGarantiaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Chamado> listar() {
        return service.listar();
    }

    @GetMapping("/projetos-entregues")
    public List<ProjetoEntregue> projetosEntregues() {
        return service.listarProjetosEntregues();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Chamado abrir(@RequestBody Abertura dados, @RequestAttribute(USUARIO_LOGADO) Usuario usuario) {
        return service.abrir(dados.projetoId(), dados.descricao(), usuario);
    }

    @PostMapping("/{id}/assumir")
    public Chamado assumir(@PathVariable Long id, @RequestAttribute(USUARIO_LOGADO) Usuario usuario) {
        return service.assumir(id, usuario);
    }

    @PostMapping("/{id}/encerrar")
    public Chamado encerrar(@PathVariable Long id, @RequestBody Encerramento dados,
                          @RequestAttribute(USUARIO_LOGADO) Usuario usuario) {
        return service.encerrar(id, dados.solucao(), usuario);
    }
}
