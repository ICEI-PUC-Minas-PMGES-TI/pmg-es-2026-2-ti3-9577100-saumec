package br.com.saumec.usuario;

import br.com.saumec.comum.VerificadorDeAcesso;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

// Login e liberado; sair e trocar a propria senha valem para qualquer usuario
// logado; o resto e so do Administrador (regras no VerificadorDeAcesso).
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
    public Map<String, Object> login(@RequestBody Map<String, String> corpo) {
        Usuario usuario = service.login(corpo.get("email"), corpo.get("senha"));

        return Map.of("usuario", usuario, "token", usuario.getToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuarioLogado) {
        service.logout(usuarioLogado);
    }

    @GetMapping
    public List<Usuario> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Usuario buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public Usuario atualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        return service.atualizar(id, usuario);
    }

    // Cada usuario troca so a propria senha (o Administrador troca pela edicao do usuario).
    @PutMapping("/{id}/senha")
    public Usuario alterarSenha(
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuarioLogado,
            @PathVariable Long id,
            @RequestBody Map<String, String> corpo) {

        if (!usuarioLogado.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você só pode alterar a sua própria senha.");
        }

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

        return service.alterarStatus(id, Boolean.TRUE.equals(corpo.get("ativo")));
    }
}
