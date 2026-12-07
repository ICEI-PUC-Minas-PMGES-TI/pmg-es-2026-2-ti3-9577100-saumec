package br.com.saumec.comum;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Backup diario do banco de producao (RNF10).
 *
 * Todo dia, no horario de saumec.backup.cron, grava um arquivo em
 * saumec.backup.pasta e apaga os backups com mais de
 * saumec.backup.dias-retencao dias.
 *
 * - PostgreSQL: chama o pg_dump (saumec.backup.pg-dump) com o usuario e a senha
 *   da configuracao e gera saumec-aaaaMMdd-HHmm.dump (formato custom, restaurado
 *   com pg_restore).
 * - H2 em arquivo: usa o comando BACKUP do proprio H2 e gera
 *   saumec-aaaaMMdd-HHmm.zip.
 * - Outro banco: so registra no log que o backup automatico nao se aplica.
 *
 * Como restaurar esta no README do backend.
 */
@Configuration
@EnableScheduling
@Profile("prod")
public class BackupBanco {

    private static final Logger log = LoggerFactory.getLogger(BackupBanco.class);

    private static final DateTimeFormatter NOME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm");

    private static final long LIMITE_PG_DUMP_MINUTOS = 30;

    private enum TipoBanco { POSTGRESQL, H2, OUTRO }

    private final JdbcTemplate jdbc;
    private final Path pasta;
    private final int diasRetencao;
    private final String urlDoBanco;
    private final String usuario;
    private final String senha;
    private final String pgDump;
    private final TipoBanco tipo;

    public BackupBanco(
            JdbcTemplate jdbc,
            @Value("${saumec.backup.pasta}") String pasta,
            @Value("${saumec.backup.dias-retencao}") int diasRetencao,
            @Value("${spring.datasource.url}") String urlDoBanco,
            @Value("${spring.datasource.username:}") String usuario,
            @Value("${spring.datasource.password:}") String senha,
            @Value("${saumec.backup.pg-dump:pg_dump}") String pgDump
    ) {
        this.jdbc = jdbc;
        this.pasta = Path.of(pasta).toAbsolutePath();
        this.diasRetencao = diasRetencao;
        this.urlDoBanco = urlDoBanco;
        this.usuario = usuario;
        this.senha = senha;
        this.pgDump = pgDump;

        if (urlDoBanco.startsWith("jdbc:postgresql:")) {
            this.tipo = TipoBanco.POSTGRESQL;
        } else if (urlDoBanco.startsWith("jdbc:h2:")) {
            this.tipo = TipoBanco.H2;
        } else {
            this.tipo = TipoBanco.OUTRO;
            log.warn("Backup automático desligado: o banco {} não é PostgreSQL nem H2. "
                    + "Use a ferramenta de backup do próprio banco.", semCredenciais(urlDoBanco));
        }
    }

    @Scheduled(cron = "${saumec.backup.cron}")
    public void fazerBackup() {
        if (tipo == TipoBanco.OUTRO) {
            log.info("Backup diário ignorado: banco não suportado ({}).", semCredenciais(urlDoBanco));
            return;
        }

        try {
            Files.createDirectories(pasta);
            String carimbo = LocalDateTime.now().format(NOME);

            Path arquivo = tipo == TipoBanco.POSTGRESQL
                    ? backupPostgres(pasta.resolve("saumec-" + carimbo + ".dump"))
                    : backupH2(pasta.resolve("saumec-" + carimbo + ".zip"));

            if (arquivo != null) {
                log.info("Backup do banco gravado em {}", arquivo);
                apagarAntigos();
            }
        } catch (Exception erro) {
            log.error("Falha no backup diário do banco", erro);
        }
    }

    private Path backupH2(Path arquivo) {
        jdbc.execute("BACKUP TO '" + arquivo.toString().replace("'", "''") + "'");
        return arquivo;
    }

    /** Devolve o arquivo gerado, ou null se o pg_dump falhar. */
    private Path backupPostgres(Path arquivo) throws IOException, InterruptedException {
        ConexaoPostgres conexao = ConexaoPostgres.daUrl(urlDoBanco);

        List<String> comando = new ArrayList<>(List.of(
                pgDump,
                "--format=custom",
                "--no-password",
                "--file=" + arquivo,
                "--host=" + conexao.host(),
                "--port=" + conexao.porta()));
        if (!usuario.isBlank()) {
            comando.add("--username=" + usuario);
        }
        comando.add(conexao.banco());

        // As mensagens do pg_dump vao para um arquivo temporario, para o waitFor
        // com limite de tempo nao ficar preso lendo a saida.
        Path mensagens = Files.createTempFile("saumec-pg_dump", ".log");
        ProcessBuilder construtor = new ProcessBuilder(comando)
                .redirectErrorStream(true)
                .redirectOutput(mensagens.toFile());
        // A senha vai por variavel de ambiente para nao aparecer na lista de processos.
        if (!senha.isEmpty()) {
            construtor.environment().put("PGPASSWORD", senha);
        }
        if (conexao.sslmode() != null) {
            construtor.environment().put("PGSSLMODE", conexao.sslmode());
        }

        try {
            Process processo = construtor.start();

            if (!processo.waitFor(LIMITE_PG_DUMP_MINUTOS, TimeUnit.MINUTES)) {
                processo.destroyForcibly();
                Files.deleteIfExists(arquivo);
                log.error("pg_dump passou de {} minutos e foi interrompido", LIMITE_PG_DUMP_MINUTOS);
                return null;
            }
            if (processo.exitValue() != 0) {
                Files.deleteIfExists(arquivo);
                log.error("pg_dump terminou com código {}: {}", processo.exitValue(),
                        new String(Files.readAllBytes(mensagens), StandardCharsets.UTF_8).trim());
                return null;
            }
            return arquivo;
        } finally {
            Files.deleteIfExists(mensagens);
        }
    }

    private void apagarAntigos() throws IOException {
        Instant limite = Instant.now().minus(diasRetencao, ChronoUnit.DAYS);

        try (Stream<Path> arquivos = Files.list(pasta)) {
            for (Path arquivo : arquivos.filter(a -> a.getFileName().toString().startsWith("saumec-")).toList()) {
                if (Files.getLastModifiedTime(arquivo).toInstant().isBefore(limite)) {
                    Files.delete(arquivo);
                    log.info("Backup antigo removido: {}", arquivo.getFileName());
                }
            }
        }
    }

    /** Tira da URL os parametros (que podem trazer usuario e senha) antes de logar. */
    private static String semCredenciais(String url) {
        int interrogacao = url.indexOf('?');
        int pontoEVirgula = url.indexOf(';');
        int corte = interrogacao < 0 ? pontoEVirgula
                : pontoEVirgula < 0 ? interrogacao : Math.min(interrogacao, pontoEVirgula);
        return corte < 0 ? url : url.substring(0, corte);
    }

    /** Partes de jdbc:postgresql://host[:porta]/banco[?parametros] usadas pelo pg_dump. */
    record ConexaoPostgres(String host, int porta, String banco, String sslmode) {

        static ConexaoPostgres daUrl(String url) {
            String resto = url.substring("jdbc:postgresql:".length());

            String parametros = "";
            int interrogacao = resto.indexOf('?');
            if (interrogacao >= 0) {
                parametros = resto.substring(interrogacao + 1);
                resto = resto.substring(0, interrogacao);
            }

            String host = "localhost";
            int porta = 5432;
            String banco;
            if (resto.startsWith("//")) {
                resto = resto.substring(2);
                int barra = resto.indexOf('/');
                String endereco = barra < 0 ? resto : resto.substring(0, barra);
                banco = barra < 0 ? "" : resto.substring(barra + 1);

                // Com varios hosts (failover), o backup usa o primeiro.
                endereco = endereco.split(",")[0];
                if (endereco.startsWith("[")) {
                    int fecha = endereco.indexOf(']');
                    host = endereco.substring(1, fecha);
                    if (endereco.length() > fecha + 2) {
                        porta = Integer.parseInt(endereco.substring(fecha + 2));
                    }
                } else if (endereco.contains(":")) {
                    host = endereco.substring(0, endereco.indexOf(':'));
                    porta = Integer.parseInt(endereco.substring(endereco.indexOf(':') + 1));
                } else if (!endereco.isEmpty()) {
                    host = endereco;
                }
            } else {
                banco = resto;
            }

            String sslmode = null;
            for (String parametro : parametros.split("&")) {
                if (parametro.startsWith("sslmode=")) {
                    sslmode = parametro.substring("sslmode=".length());
                }
            }

            return new ConexaoPostgres(host, porta, banco.isEmpty() ? "saumec" : banco, sslmode);
        }
    }

}
