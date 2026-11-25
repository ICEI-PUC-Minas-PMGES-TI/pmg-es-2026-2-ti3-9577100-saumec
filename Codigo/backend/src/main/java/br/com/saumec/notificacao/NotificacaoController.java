package br.com.saumec.notificacao;

import br.com.saumec.comum.VerificadorDeAcesso;
import br.com.saumec.usuario.Usuario;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    private final NotificacaoService service;

    public NotificacaoController(NotificacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<NotificacaoService.NotificacaoResponse> listar() {
        return service.listarNaoLidas();
    }

    @PutMapping("/{id}/lida")
    public NotificacaoService.NotificacaoResponse marcarComoLida(
            @PathVariable Long id,
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuario) {
        return service.marcarComoLida(id, usuario);
    }

    @PutMapping("/lidas")
    public Map<String, Integer> marcarTodasComoLidas(
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuario) {
        return Map.of("marcadas", service.marcarTodasComoLidas(usuario));
    }
}
