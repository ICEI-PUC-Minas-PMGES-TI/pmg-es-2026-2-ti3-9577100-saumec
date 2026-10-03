package br.com.saumec.comum;

import br.com.saumec.usuario.Usuario;
import br.com.saumec.usuario.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Confere, antes de cada chamada da API, se quem chamou fez login.
 *
 * Ao fazer login, o usuario recebe um token (um codigo aleatorio).
 * O React manda esse token em toda chamada, no cabecalho
 * "Authorization: Bearer <token>". Aqui procuramos o usuario dono
 * do token e conferimos se o grupo dele pode usar aquela parte da API.
 *
 * Login e cadastro ficam liberados, senao ninguem conseguiria entrar.
 */
@Configuration
public class VerificadorDeAcesso implements WebMvcConfigurer, HandlerInterceptor {

    private final UsuarioRepository usuarioRepository;

    public VerificadorDeAcesso(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(this).addPathPatterns("/api/**");
    }

    @Override
    public boolean preHandle(
            HttpServletRequest requisicao,
            HttpServletResponse resposta,
            Object handler) {

        String caminho = requisicao.getRequestURI();
        String metodo = requisicao.getMethod();

        // OPTIONS e a pergunta que o navegador faz antes da chamada de verdade (CORS).
        if (metodo.equals("OPTIONS")
                || caminho.equals("/api/usuarios/login")
                || caminho.equals("/api/usuarios/cadastro")) {
            return true;
        }

        Usuario usuario = buscarUsuarioDoToken(requisicao.getHeader("Authorization"));

        if (usuario == null || !usuario.isAtivo()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Faca login para continuar."
            );
        }

        String grupo = usuario.getGrupo() == null ? "" : usuario.getGrupo().getNome();

        // O Administrador pode usar todas as partes do sistema.
        if (grupo.equals("Administrador")) {
            return true;
        }

        if (rotaDoAdministrador(caminho, metodo) && !grupo.equals("Administrador")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas o Administrador pode usar esta funcao."
            );
        }

        if (caminho.startsWith("/api/compras") && !grupo.equals("Comprador")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas o Comprador pode usar esta funcao."
            );
        }

        if (caminho.startsWith("/api/fornecedores") && !grupo.equals("Comprador")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas o Comprador pode usar esta funcao."
            );
        }

        if (caminho.startsWith("/api/recebimentos") && !grupo.equals("Almoxarifado")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas o Almoxarifado pode usar esta funcao."
            );
        }

        if (caminho.startsWith("/api/estoque")
                && !grupo.equals("Comprador")
                && !grupo.equals("Almoxarifado")
                && !grupo.equals("Administrador")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas Compras, Almoxarifado e Administrador podem consultar o estoque."
            );
        }

        return true;
    }

    private Usuario buscarUsuarioDoToken(String cabecalho) {
        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            return null;
        }

        String token = cabecalho.substring("Bearer ".length());

        return usuarioRepository.findByToken(token).orElse(null);
    }

    // Gerenciar usuarios e criar grupos e so do Administrador.
    // Trocar a propria senha fica liberado para qualquer usuario logado.
    private boolean rotaDoAdministrador(String caminho, String metodo) {
        if (caminho.startsWith("/api/grupos")) {
            return metodo.equals("POST");
        }

        return caminho.startsWith("/api/usuarios") && !caminho.endsWith("/senha");
    }

}
