package br.com.saumec.sobra;

import br.com.saumec.comum.VerificadorDeAcesso;
import br.com.saumec.usuario.Usuario;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sobras")
public class SobraController {

    private final SobraService service;

    public SobraController(SobraService service) {
        this.service = service;
    }

    @GetMapping
    public List<SobraMaterial> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SobraMaterial registrar(
            @RequestBody SobraService.SobraRequest dados,
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuario) {
        return service.registrar(dados, usuario);
    }

    @PostMapping("/{id}/devolver")
    public SobraMaterial devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}
