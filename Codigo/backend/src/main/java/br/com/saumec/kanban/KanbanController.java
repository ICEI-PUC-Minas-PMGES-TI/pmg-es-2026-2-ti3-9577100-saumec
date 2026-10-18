package br.com.saumec.kanban;

import br.com.saumec.comum.VerificadorDeAcesso;
import br.com.saumec.usuario.Usuario;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kanban")
public class KanbanController {

    private final KanbanService service;

    public KanbanController(KanbanService service) {
        this.service = service;
    }

    @GetMapping
    public List<CartaoKanban> listar() {
        return service.listar();
    }

    // Colunas do quadro, na ordem, com os campos exigidos para sair de cada uma.
    @GetMapping("/etapas")
    public List<Map<String, Object>> etapas() {
        return Arrays.stream(EtapaKanban.values())
                .map(etapa -> Map.<String, Object>of(
                        "nome", etapa.getNome(),
                        "camposObrigatorios", etapa.getCamposObrigatorios()))
                .toList();
    }

    @GetMapping("/{id}")
    public CartaoKanban buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/{id}/historico")
    public List<MudancaEtapa> historico(@PathVariable Long id) {
        return service.historico(id);
    }

    @PutMapping("/{id}/dados")
    public CartaoKanban salvarDados(@PathVariable Long id, @RequestBody DadosEtapaRequest dados) {
        return service.salvarDados(id, dados);
    }

    @PostMapping("/{id}/avancar")
    public CartaoKanban avancar(
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuarioLogado,
            @PathVariable Long id) {
        return service.avancar(id, usuarioLogado);
    }
}
