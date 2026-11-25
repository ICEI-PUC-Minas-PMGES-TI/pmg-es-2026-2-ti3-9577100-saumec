package br.com.saumec.apontamentohoras;

import br.com.saumec.comum.VerificadorDeAcesso;
import br.com.saumec.usuario.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/apontamentos-horas")
public class ApontamentoHorasController {
    private final ApontamentoHorasService service;

    public ApontamentoHorasController(ApontamentoHorasService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApontamentoHorasResponse> listar(HttpServletRequest request) {
        Usuario usuario = (Usuario) request.getAttribute(VerificadorDeAcesso.USUARIO_LOGADO);
        return service.listarDoUsuario(usuario.getId());
    }

    @PostMapping
    public ApontamentoHorasResponse criar(
            @RequestBody ApontamentoHorasRequest dados,
            HttpServletRequest request) {
        Usuario usuario = (Usuario) request.getAttribute(VerificadorDeAcesso.USUARIO_LOGADO);
        return service.criar(usuario, dados);
    }
}
