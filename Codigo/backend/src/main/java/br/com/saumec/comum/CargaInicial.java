package br.com.saumec.comum;

import br.com.saumec.grupo.Grupo;
import br.com.saumec.grupo.GrupoRepository;
import br.com.saumec.usuario.Usuario;
import br.com.saumec.usuario.UsuarioRepository;
import br.com.saumec.usuario.UsuarioService;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Em producao o data.sql nao roda. Na primeira vez que o sistema sobe com o
 * banco vazio, esta classe cria os grupos iniciais e o primeiro Administrador
 * (e-mail e senha vem das variaveis SAUMEC_ADMIN_EMAIL e SAUMEC_ADMIN_SENHA).
 * Nas vezes seguintes nao faz nada.
 */
@Component
@Profile("prod")
public class CargaInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private static final List<String> GRUPOS =
            List.of("Funcionário", "Comprador", "Administrador", "Almoxarifado", "Comercial", "Projetista", "Gestor");

    private final GrupoRepository grupoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String emailAdmin;
    private final String senhaAdmin;

    public CargaInicial(
            GrupoRepository grupoRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${saumec.admin.email}") String emailAdmin,
            @Value("${saumec.admin.senha}") String senhaAdmin
    ) {
        this.grupoRepository = grupoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailAdmin = emailAdmin;
        this.senhaAdmin = senhaAdmin;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        List<String> gruposCriados = new ArrayList<>();
        for (String nome : GRUPOS) {
            if (grupoRepository.existsByNomeIgnoreCase(nome)) {
                continue;
            }

            Grupo grupo = new Grupo();
            grupo.setNome(nome);
            grupoRepository.save(grupo);
            gruposCriados.add(nome);
        }
        if (!gruposCriados.isEmpty()) {
            log.info("Grupos iniciais criados: {}", gruposCriados);
        }

        for (Grupo grupo : grupoRepository.findAll()) {
            if (List.of("Funcionário", "Projetista", "Gestor", "Administrador")
                    .contains(grupo.getNome())) {
                grupo.getPaginasPermitidas().add("apontamento-horas");
                grupoRepository.save(grupo);
            }
        }

        if (usuarioRepository.count() > 0) {
            return;
        }

        if (senhaAdmin == null || senhaAdmin.length() < UsuarioService.TAMANHO_MINIMO_SENHA) {
            log.error("Banco sem usuários: defina SAUMEC_ADMIN_SENHA (mínimo {} caracteres) "
                    + "para criar o primeiro Administrador.", UsuarioService.TAMANHO_MINIMO_SENHA);
            return;
        }

        Grupo administrador = grupoRepository.findAll().stream()
                .filter(grupo -> "Administrador".equals(grupo.getNome()))
                .findFirst()
                .orElseThrow();

        Usuario admin = new Usuario();
        admin.setNome("Administrador");
        admin.setEmail(emailAdmin);
        admin.setSenha(passwordEncoder.encode(senhaAdmin));
        admin.setAtivo(true);
        admin.setGrupo(administrador);
        usuarioRepository.save(admin);

        log.info("Primeiro Administrador criado: {}", emailAdmin);
    }

}
