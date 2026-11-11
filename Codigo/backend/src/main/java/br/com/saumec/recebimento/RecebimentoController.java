package br.com.saumec.recebimento;

import br.com.saumec.comum.VerificadorDeAcesso;
import br.com.saumec.compra.Compra;
import br.com.saumec.usuario.Usuario;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recebimentos")
public class RecebimentoController {

    private final RecebimentoService service;

    public RecebimentoController(RecebimentoService service) {
        this.service = service;
    }

    @GetMapping("/pendentes")
    public List<Compra> listarPendentes() {
        return service.listarPendentes();
    }

    @GetMapping("/{id}/divergencias")
    public List<DivergenciaRecebimento> listarDivergencias(@PathVariable Long id) {
        return service.listarDivergencias(id);
    }

    @PostMapping("/{id}/confirmar")
    public Compra confirmar(
            @PathVariable Long id,
            @RequestBody RecebimentoRequest recebimento,
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuario
    ) {
        return service.confirmar(id, recebimento, usuario);
    }

}
