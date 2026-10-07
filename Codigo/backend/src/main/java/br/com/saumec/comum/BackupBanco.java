package br.com.saumec.comum;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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
 * Backup diario do banco H2 de producao (RNF10).
 *
 * Todo dia, no horario de saumec.backup.cron, gera um arquivo
 * saumec-aaaaMMdd-HHmm.zip em saumec.backup.pasta e apaga os backups com mais
 * de saumec.backup.dias-retencao dias. Para restaurar: pare a API e use
 * org.h2.tools.RunScript / Restore com o zip (ver README do backend).
 *
 * Se o banco de producao nao for H2, use a ferramenta de backup do proprio banco.
 */
@Configuration
@EnableScheduling
@Profile("prod")
public class BackupBanco {

    private static final Logger log = LoggerFactory.getLogger(BackupBanco.class);

    private static final DateTimeFormatter NOME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm");

    private final JdbcTemplate jdbc;
    private final Path pasta;
    private final int diasRetencao;
    private final boolean bancoH2;

    public BackupBanco(
            JdbcTemplate jdbc,
            @Value("${saumec.backup.pasta}") String pasta,
            @Value("${saumec.backup.dias-retencao}") int diasRetencao,
            @Value("${spring.datasource.url}") String urlDoBanco
    ) {
        this.jdbc = jdbc;
        this.pasta = Path.of(pasta).toAbsolutePath();
        this.diasRetencao = diasRetencao;
        this.bancoH2 = urlDoBanco.startsWith("jdbc:h2:");
    }

    @Scheduled(cron = "${saumec.backup.cron}")
    public void fazerBackup() {
        if (!bancoH2) {
            return;
        }

        try {
            Files.createDirectories(pasta);
            Path arquivo = pasta.resolve("saumec-" + LocalDateTime.now().format(NOME) + ".zip");

            jdbc.execute("BACKUP TO '" + arquivo.toString().replace("'", "''") + "'");
            log.info("Backup do banco gravado em {}", arquivo);

            apagarAntigos();
        } catch (Exception erro) {
            log.error("Falha no backup diário do banco", erro);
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

}
