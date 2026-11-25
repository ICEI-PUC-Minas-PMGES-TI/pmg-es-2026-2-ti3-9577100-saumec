
package br.com.saumec.comum;

import br.com.saumec.consumo.PermissaoConsumo;
import br.com.saumec.garantia.PermissaoGarantia;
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

@Configuration
public class VerificadorDeAcesso implements WebMvcConfigurer, HandlerInterceptor {

    public static final String USUARIO_LOGADO = "usuarioLogado";

    private static final String ADMINISTRADOR = "Administrador";
    private static final String COMPRADOR = "Comprador";
    private static final String ALMOXARIFADO = "Almoxarifado";
    private static final String COMERCIAL = "Comercial";
    private static final String PROJETISTA = "Projetista";
    private static final String GESTOR = "Gestor";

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

        // Permite as requisições preliminares do navegador (CORS).
        if (metodo.equals("OPTIONS")) {
            return true;
        }

        // O login não exige autenticação.
        if (caminho.equals("/api/usuarios/login")) {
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

        // O Administrador tem acesso completo.
        if (grupo.equals(ADMINISTRADOR)) {
            return true;
        }

        // Permite sair e trocar a própria senha.
        if (caminho.equals("/api/usuarios/logout")
                || caminho.matches("^/api/usuarios/\\d+/senha$")) {
            return true;
        }

        // RF40: consulta do gestor; respeita a permissão configurada no grupo.
        if (caminho.startsWith("/api/acompanhamento-projetos")) {
            if (!metodo.equals("GET") || !GESTOR.equals(grupo)
                    || !usuario.getGrupo().getPaginasPermitidas().contains("acompanhamento-projetos")) {
                negar("Apenas Gestor e Administrador podem consultar o acompanhamento de projetos.");
            }
            return true;
        }

        // Regras específicas que já existiam na main.
        // Projetos/OS (T3/T5): consulta liberada a qualquer autenticado
        // (o Kanban precisa listar os Projetos/OS); escrita e prazos só
        // para Projetista, Gestor e Administrador.
        if (caminho.startsWith("/api/projetos-os")) {
            boolean escrita = caminho.endsWith("/prazos") || !metodo.equals("GET");
            if (escrita && !Set.of(PROJETISTA, GESTOR).contains(grupo)) {
                negar("Apenas Projetista, Gestor e Administrador podem gerenciar prazos e projetos.");
            }
            return true;
        }

        if (caminho.startsWith("/api/apontamentos-horas")) {
            if (!Set.of("Funcionário", PROJETISTA, GESTOR).contains(grupo)
                    || usuario.getGrupo() == null
                    || !usuario.getGrupo().getPaginasPermitidas().contains("apontamento-horas")) {
                negar("Apenas Funcionário, Projetista e Gestor podem apontar horas.");
            }
            return true;
        }

        // Notificações de novas solicitações (RF23/T7): só Comprador
        // (e o Administrador, já liberado acima).
        if (caminho.startsWith("/api/notificacoes")) {
            if (!grupo.equals(COMPRADOR)) {
                negar("Apenas o Comprador recebe as notificações de novas solicitações.");
            }
            return true;
        }

        if (caminho.equals("/api/estoque/baixas") && metodo.equals("POST")
                && !grupo.equals(ALMOXARIFADO)) {
            negar("Apenas o Almoxarifado pode registrar baixas de material.");
        }

        // Orçamento comercial (RF05/T2): registrar e consultar só o Comercial.
        if (caminho.startsWith("/api/orcamentos")) {
            if (!grupo.equals(COMERCIAL)) {
                negar("Apenas o Comercial pode registrar e consultar orçamentos.");
            }
            return true;
        }

        // Clientes (RF05/T1): cadastrar, editar e inativar só o Comercial
        // (e o Administrador, já liberado acima). A consulta é liberada também
        // ao Projetista e ao Gestor, porque Projetos/OS e o Kanban mostram o
        // cliente do card.
        if (caminho.startsWith("/api/clientes")) {
            if (metodo.equals("GET")) {
                if (!Set.of(COMERCIAL, PROJETISTA, GESTOR).contains(grupo)) {
                    negar("Você não tem permissão para consultar clientes.");
                }
            } else if (!grupo.equals(COMERCIAL)) {
                negar("Apenas o Comercial pode gerenciar clientes.");
            }
            return true;
        }

        // Catálogo de materiais (RF08): consulta liberada a quem tem a tela;
        // alterar (criar, editar, excluir) só Comprador, Almoxarifado e Admin.
        if (caminho.startsWith("/api/materiais")
                && !metodo.equals("GET")
                && !Set.of(COMPRADOR, ALMOXARIFADO).contains(grupo)) {
            negar("Apenas o Comprador e o Almoxarifado podem alterar o catálogo de materiais.");
        }

        // Mantém a criação e o gerenciamento de usuários restritos
        // ao Administrador.
        if (rotaDoAdministrador(caminho, metodo)) {
            negar("Apenas o Administrador pode usar esta função.");
        }

        if (rotaDeGarantia(caminho) && !PermissaoGarantia.PERFIS.contains(grupo)) {
            negar("Seu grupo não pode usar os chamados de garantia.");
        }

        // Descobre qual permissão é necessária para a rota.
        String pagina = obterPaginaNecessaria(caminho, metodo);

        // Não libera uma rota desconhecida sem uma regra de acesso.
        if (pagina == null) {
            negar("A rota da API ainda não possui uma regra de acesso configurada.");
        }

        Set<String> permissoes = usuario.getGrupo() == null
                ? Set.of()
                : usuario.getGrupo().getPaginasPermitidas();

        if (permissoes == null || !permissoes.contains(pagina)) {
            String mensagem = switch (pagina) {
                case "compras", "cotacao", "fornecedores" ->
                        "Apenas o Comprador pode usar esta função.";
                case "recebimento-materiais", "sobras" ->
                        "Apenas o Almoxarifado pode usar esta função.";
                case "estoque" ->
                        "Você não tem permissão para consultar o estoque.";
                case "indicadores-compras" ->
                        "Apenas Gestor e Administrador podem consultar os indicadores de compras.";
                case PermissaoConsumo.CONSUMO ->
                        "Apenas Gestor e Administrador podem consultar o consumo por projeto.";
                case PermissaoConsumo.COMPARATIVO ->
                        "Apenas Gestor e Administrador podem consultar o comparativo do projeto.";
                case "historico" ->
                        "Apenas Gestor e Administrador podem consultar o histórico de alterações.";
                case "usuarios", "grupos" ->
                        "Apenas o Administrador pode usar esta função.";
                case "kanban" ->
                        "Apenas Comercial, Projetista e Gestor podem usar o painel Kanban.";
                default ->
                        "Seu grupo não tem permissão para acessar esta função.";
            };

            negar(mensagem);
        }

        return true;
    }

    private boolean rotaDeGarantia(String caminho) {
        String rota = "/api/" + PermissaoGarantia.PAGINA;
        return caminho.equals(rota) || caminho.startsWith(rota + "/");
    }

    private String obterPaginaNecessaria(String caminho, String metodo) {
        if (rotaDeGarantia(caminho)) {
            return PermissaoGarantia.PAGINA;
        }

        if (caminho.startsWith("/api/compras")) {
            return "compras";
        }

        // Indicadores de compras (RF42/T7): consulta do Gestor e do Administrador.
        if (caminho.startsWith("/api/indicadores-compras")) {
            return "indicadores-compras";
        }

        // Consumo por projeto (RF36/T3) e comparativo do projeto (RF41/T4):
        // consultas do Gestor e do Administrador.
        if (caminho.startsWith("/api/consumo-projetos")) {
            return metodo.equals("GET") ? PermissaoConsumo.CONSUMO : null;
        }

        if (caminho.startsWith("/api/comparativo-projetos")) {
            return metodo.equals("GET") ? PermissaoConsumo.COMPARATIVO : null;
        }

        // Histórico de alterações (RF12 e RF43/T5): consulta do Gestor e do Administrador.
        if (caminho.startsWith("/api/historico")) {
            return "historico";
        }

        if (caminho.startsWith("/api/fornecedores")) {
            return "fornecedores";
        }

        // Painel Kanban (RF09, RF10, RF11): Comercial, Projetista e Gestor.
        if (caminho.startsWith("/api/kanban")) {
            return "kanban";
        }

        if (ROTA_DE_COMPRAS_NA_SOLICITACAO.matcher(caminho).matches()) {
            return "cotacao";
        }

        if (caminho.startsWith("/api/estoque")) {
            return "estoque";
        }

        if (caminho.startsWith("/api/recebimentos")) {
            return "recebimento-materiais";
        }

        if (caminho.startsWith("/api/sobras")) {
            return "sobras";
        }

        if (caminho.startsWith("/api/materiais")) {
            return "catalogo-materiais";
        }

        if (caminho.startsWith("/api/grupos")) {
            return "grupos";
        }

        if (caminho.startsWith("/api/usuarios")) {
            return "usuarios";
        }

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
