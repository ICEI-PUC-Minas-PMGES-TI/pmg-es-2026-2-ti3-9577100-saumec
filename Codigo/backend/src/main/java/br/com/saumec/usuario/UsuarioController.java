package br.com.saumec.usuario;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/cadastro")
    public Usuario cadastrar(@RequestBody Usuario usuario) {
        return service.cadastrar(usuario);
    }

    @PostMapping("/login")
    public Usuario login(@RequestBody Map<String, String> corpo) {
        return service.login(corpo.get("email"), corpo.get("senha"));
    }

    @GetMapping
    public List<Usuario> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Usuario buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}/senha")
    public Usuario alterarSenha(
            @PathVariable Long id,
            @RequestBody Map<String, String> corpo) {

        return service.alterarSenha(
                id,
                corpo.get("senhaAtual"),
                corpo.get("novaSenha")
        );
    }

    @PutMapping("/{id}/ativo")
    public Usuario alterarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> corpo) {

        return service.alterarStatus(
                id,
                corpo.get("ativo")
        );
    }
}