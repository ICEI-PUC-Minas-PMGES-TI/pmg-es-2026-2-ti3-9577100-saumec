package br.com.saumec.usuario;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import br.com.saumec.grupo.Grupo;
import br.com.saumec.grupo.GrupoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    // Tempo de uma sessao: depois disso o usuario precisa entrar de novo.
    public static final int HORAS_DE_SESSAO = 8;

    public static final int TAMANHO_MINIMO_SENHA = 6;

    private static final String ADMINISTRADOR = "Administrador";

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UsuarioRepository repository;
    private final GrupoRepository grupoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            GrupoRepository grupoRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.grupoRepository = grupoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrar(Usuario usuario) {
        validarDados(usuario.getNome(), usuario.getEmail());
        validarSenha(usuario.getSenha());

        if (repository.existsByEmail(usuario.getEmail().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        usuario.setId(null);
        usuario.setEmail(usuario.getEmail().trim());
        usuario.setGrupo(buscarGrupo(usuario.getGrupo()));

        // Todo usuario novo comeca ativo e sem sessao.
        usuario.setAtivo(true);
        usuario.setToken(null);
        usuario.setTokenExpiraEm(null);

        // Criptografa a senha antes de salvar
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        return repository.save(usuario);
    }

    public Usuario login(String email, String senha) {
        Usuario usuario = repository.findByEmail(email == null ? "" : email.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha inválidos."
                ));

        if (senha == null || !passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }

        if (!usuario.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário desativado.");
        }

        // A cada login um codigo novo, valido por algumas horas.
        usuario.setToken(UUID.randomUUID().toString());
        usuario.setTokenExpiraEm(LocalDateTime.now().plusHours(HORAS_DE_SESSAO));

        return repository.save(usuario);
    }

    public void logout(Usuario usuario) {
        usuario.setToken(null);
        usuario.setTokenExpiraEm(null);
        repository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));
    }

    public Usuario alterarSenha(Long id, String senhaAtual, String novaSenha) {
        Usuario usuario = buscarPorId(id);

        // 400 e nao 401: o usuario continua logado, so errou a senha atual.
        if (senhaAtual == null || !passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new IllegalArgumentException("Senha atual incorreta.");
        }

        validarSenha(novaSenha);

        usuario.setSenha(passwordEncoder.encode(novaSenha));

        return repository.save(usuario);
    }

    public Usuario alterarStatus(Long id, boolean ativo) {
        Usuario usuario = buscarPorId(id);

        if (!ativo) {
            protegerUltimoAdministrador(usuario);
            usuario.setToken(null);
            usuario.setTokenExpiraEm(null);
        }

        usuario.setAtivo(ativo);
        return repository.save(usuario);
    }

    public Usuario atualizar(Long id, Usuario dados) {
        Usuario usuario = buscarPorId(id);

        validarDados(dados.getNome(), dados.getEmail());

        String email = dados.getEmail().trim();

        if (!usuario.getEmail().equalsIgnoreCase(email) && repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        Grupo novoGrupo = dados.getGrupo() != null && dados.getGrupo().getId() != null
                ? buscarGrupo(dados.getGrupo())
                : usuario.getGrupo();

        boolean deixaDeSerAdministradorAtivo = (!dados.isAtivo() || !ehAdministrador(novoGrupo));

        if (deixaDeSerAdministradorAtivo) {
            protegerUltimoAdministrador(usuario);
        }

        usuario.setNome(dados.getNome().trim());
        usuario.setEmail(email);
        usuario.setAtivo(dados.isAtivo());
        usuario.setGrupo(novoGrupo);

        if (!dados.isAtivo()) {
            usuario.setToken(null);
            usuario.setTokenExpiraEm(null);
        }

        // Senha em branco mantem a senha atual
        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            validarSenha(dados.getSenha());
            usuario.setSenha(passwordEncoder.encode(dados.getSenha()));
        }

        return repository.save(usuario);
    }

    public static boolean ehAdministrador(Usuario usuario) {
        return usuario != null && ehAdministrador(usuario.getGrupo());
    }

    private static boolean ehAdministrador(Grupo grupo) {
        return grupo != null && ADMINISTRADOR.equals(grupo.getNome());
    }

    // O sistema nunca pode ficar sem nenhum Administrador ativo.
    private void protegerUltimoAdministrador(Usuario usuario) {
        if (usuario.isAtivo()
                && ehAdministrador(usuario)
                && repository.countByAtivoTrueAndGrupoNome(ADMINISTRADOR) <= 1) {
            throw new IllegalStateException(
                    "Este é o único Administrador ativo; cadastre outro antes de inativá-lo ou trocar o grupo.");
        }
    }

    private Grupo buscarGrupo(Grupo grupo) {
        if (grupo == null || grupo.getId() == null) {
            throw new IllegalArgumentException("Selecione o grupo do usuário.");
        }

        return grupoRepository.findById(grupo.getId())
                .orElseThrow(() -> new IllegalArgumentException("Grupo não encontrado."));
    }

    private void validarDados(String nome, String email) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O campo nome é obrigatório.");
        }

        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.isBlank() || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalArgumentException(
                    "A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
    }
}
