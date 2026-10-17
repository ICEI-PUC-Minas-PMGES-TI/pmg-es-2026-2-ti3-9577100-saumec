package br.com.saumec.comum;

import br.com.saumec.usuario.Usuario;
import br.com.saumec.usuario.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Confere, antes de cada chamada da API, se quem chamou fez login.
 *
 * Ao fazer login, o usuario recebe um token (um codigo aleatorio com validade).
 * O React manda esse token em toda chamada, no cabecalho
 * "Authorization: Bearer <token>". Aqui procuramos o usuario dono
 * do token e conferimos se o grupo dele pode usar aquela parte da API.
 *
 * O usuario encontrado fica guardado na requisicao (atributo USUARIO_LOGADO),
 * para os controladores saberem quem esta chamando.
 *
 * So o login fica liberado. Criar usuario e tarefa do Administrador.
 */
@Configuration
public class VerificadorDeAcesso implements WebMvcConfigurer, HandlerInterceptor {

    public static final String USUARIO_LOGADO = "usuarioLogado";

    private static final String ADMINISTRADOR = "Administrador";
    private static final String COMPRADOR = "Comprador";
    private static final String ALMOXARIFADO = "Almoxarifado";

    // /api/solicitacoes/{id}/cotacoes... e /api/solicitacoes/{id}/status
    private static final Pattern ROTA_DE_COMPRAS_NA_SOLICITACAO =
            Pattern.compile("^/api/solicitacoes/\\d+/(cotacoes(/.*)?|status)$");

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

    if (metodo.equals("OPTIONS") || caminho.equals("/api/usuarios/login")) {
        return true;
    }

    Usuario usuario = buscarUsuarioDoToken(
            requisicao.getHeader("Authorization")
    );

    if (usuario == null || !usuario.isAtivo()) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Sua sessão expirou. Faça login para continuar."
        );
    }

    requisicao.setAttribute(USUARIO_LOGADO, usuario);

    String grupo = usuario.getGrupo() == null
            ? ""
            : usuario.getGrupo().getNome();

    if (grupo.equals(ADMINISTRADOR)) {
        return true;
    }

    // Permite sair e trocar a própria senha.
    if (caminho.equals("/api/usuarios/logout")
            || caminho.matches("^/api/usuarios/\\d+/senha$")) {
        return true;
    }

    String pagina = obterPaginaNecessaria(caminho, metodo);

    // Não libera automaticamente uma rota desconhecida.
    if (pagina == null) {
        return true;
    }

    Set<String> permissoes = usuario.getGrupo() == null
            ? Set.of()
            : usuario.getGrupo().getPaginasPermitidas();

    if (permissoes == null || !permissoes.contains(pagina)) {
        String mensagem = switch (pagina) {
            case "compras", "cotacao", "fornecedores" ->
                    "Apenas o Comprador pode usar esta função.";
            case "recebimento-materiais" ->
                    "Apenas o Almoxarifado pode usar esta função.";
            case "estoque" ->
                    "Você não tem permissão para consultar o estoque.";
            case "usuarios", "grupos" ->
                    "Apenas o Administrador pode usar esta função.";
            default ->
                    "Seu grupo não tem permissão para acessar esta função.";
        };

        negar(mensagem);
    }

    return true;
}

private String obterPaginaNecessaria(String caminho, String metodo) {

    if (caminho.startsWith("/api/compras")) return "compras";
    if (caminho.startsWith("/api/fornecedores")) return "fornecedores";
    if (ROTA_DE_COMPRAS_NA_SOLICITACAO.matcher(caminho).matches()) {
        return "cotacao";
    }
    if (caminho.startsWith("/api/estoque")) return "estoque";
    if (caminho.startsWith("/api/recebimentos")) return "recebimento-materiais";
    if (caminho.startsWith("/api/materiais")) return "catalogo-materiais";
    if (caminho.startsWith("/api/grupos")) return "grupos";
    if (caminho.startsWith("/api/usuarios")) return "usuarios";

    if (caminho.startsWith("/api/solicitacoes")) {
        return metodo.equals("POST")
                ? "solicitacao-material"
                : "painel";
    }

    return null;
}


    private Usuario buscarUsuarioDoToken(String cabecalho) {
        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            return null;
        }

        String token = cabecalho.substring("Bearer ".length());

        return usuarioRepository.findByToken(token)
                .filter(usuario -> usuario.getTokenExpiraEm() != null
                        && usuario.getTokenExpiraEm().isAfter(LocalDateTime.now()))
                .orElse(null);
    }

    // Gerenciar usuarios e criar grupos e so do Administrador.
    // Sair e trocar a propria senha ficam liberados para qualquer usuario logado
    // (o UsuarioController confere se a senha trocada e a do proprio usuario).
    private boolean rotaDoAdministrador(String caminho, String metodo) {
        if (caminho.startsWith("/api/grupos")) {
            return metodo.equals("POST");
        }

        return caminho.startsWith("/api/usuarios")
                && !caminho.equals("/api/usuarios/logout")
                && !caminho.endsWith("/senha");
    }

    private void negar(String mensagem) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, mensagem);
    }

}
