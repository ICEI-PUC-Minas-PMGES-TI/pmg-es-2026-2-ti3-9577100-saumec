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
    private static final String COMERCIAL = "Comercial";
    private static final String PROJETISTA = "Projetista";
    private static final String GESTOR = "Gestor";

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

        // OPTIONS e a pergunta que o navegador faz antes da chamada de verdade (CORS).
        if (metodo.equals("OPTIONS") || caminho.equals("/api/usuarios/login")) {
            return true;
        }

        Usuario usuario = buscarUsuarioDoToken(requisicao.getHeader("Authorization"));

        if (usuario == null || !usuario.isAtivo()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Sua sessão expirou. Faça login para continuar."
            );
        }

        requisicao.setAttribute(USUARIO_LOGADO, usuario);

        String grupo = usuario.getGrupo() == null ? "" : usuario.getGrupo().getNome();

        // O Administrador pode usar todas as partes do sistema.
        if (grupo.equals(ADMINISTRADOR)) {
            return true;
        }

        if (caminho.startsWith("/api/projetos-os")
                && (caminho.endsWith("/prazos") || !metodo.equals("GET"))
                && !Set.of(PROJETISTA, GESTOR).contains(grupo)) {
            negar("Apenas Projetista, Gestor e Administrador podem gerenciar prazos e projetos.");
        }

        if (rotaDoAdministrador(caminho, metodo)) {
            negar("Apenas o Administrador pode usar esta função.");
        }

        if (caminho.startsWith("/api/orcamentos")
                && !grupo.equals(COMERCIAL)) {
            negar("Apenas o Comercial pode registrar e consultar orçamentos.");
        }

        // Clientes: o Comercial cadastra; projetos e Kanban também consultam a lista.
        if (caminho.startsWith("/api/clientes")) {
            boolean podeConsultar = Set.of(COMERCIAL, PROJETISTA, GESTOR).contains(grupo);
            if (!podeConsultar || (!metodo.equals("GET") && !grupo.equals(COMERCIAL))) {
                negar("Apenas o Comercial e o Administrador podem cadastrar e alterar clientes.");
            }
        }

        if (caminho.startsWith("/api/kanban") && !Set.of(COMERCIAL, PROJETISTA, GESTOR).contains(grupo)) {
            negar("Apenas Comercial, Projetista, Gestor e Administrador podem usar o painel Kanban.");
        }

        if ((caminho.startsWith("/api/compras")
                || caminho.startsWith("/api/fornecedores")
                || ROTA_DE_COMPRAS_NA_SOLICITACAO.matcher(caminho).matches())
                && !grupo.equals(COMPRADOR)) {
            negar("Apenas o Comprador pode usar esta função.");
        }

        if (caminho.startsWith("/api/recebimentos") && !grupo.equals(ALMOXARIFADO)) {
            negar("Apenas o Almoxarifado pode usar esta função.");
        }

        if (caminho.startsWith("/api/estoque") && !Set.of(COMPRADOR, ALMOXARIFADO).contains(grupo)) {
            negar("Apenas Compras, Almoxarifado e Administrador podem consultar o estoque.");
        }

        // Todos consultam o catalogo; so Compras e Almoxarifado alteram.
        if (caminho.startsWith("/api/materiais")
                && !metodo.equals("GET")
                && !Set.of(COMPRADOR, ALMOXARIFADO).contains(grupo)) {
            negar("Apenas Compras, Almoxarifado e Administrador podem alterar o catálogo.");
        }

        return true;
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
