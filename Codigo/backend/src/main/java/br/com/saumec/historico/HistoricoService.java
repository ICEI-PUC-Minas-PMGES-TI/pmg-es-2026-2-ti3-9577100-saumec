package br.com.saumec.historico;

import br.com.saumec.comum.VerificadorDeAcesso;
import br.com.saumec.usuario.Usuario;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * RF12 e RF43 (T5): grava e consulta o histórico de alterações.
 * O responsável é o usuário logado na requisição; fora de uma requisição
 * (carga inicial, tarefas internas) fica em branco.
 */
@Service
public class HistoricoService {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final int TAMANHO_MAXIMO_PAGINA = 100;

    private final HistoricoAlteracaoRepository repository;

    public HistoricoService(HistoricoAlteracaoRepository repository) {
        this.repository = repository;
    }

    public record ItemHistorico(
            Long id,
            LocalDateTime dataHora,
            String tipo,
            String tipoEntidade,
            Long entidadeId,
            String registro,
            String acao,
            String acaoCodigo,
            String descricao,
            Long responsavelId,
            String responsavel) {
    }

    public record Responsavel(Long id, String nome) {
    }

    // "responsaveis" traz todos que já aparecem no histórico, para o filtro da tela.
    public record Pagina(
            List<ItemHistorico> registros,
            long total,
            int pagina,
            int totalPaginas,
            List<Responsavel> responsaveis) {
    }

    @Transactional
    public HistoricoAlteracao registrar(
            TipoEntidade tipo, Long entidadeId, String registro, AcaoHistorico acao, String descricao) {

        HistoricoAlteracao historico = new HistoricoAlteracao();
        historico.setDataHora(LocalDateTime.now(FUSO));
        historico.setTipoEntidade(tipo);
        historico.setEntidadeId(entidadeId);
        historico.setRegistro(limitar(registro, 200));
        historico.setAcao(acao);
        historico.setDescricao(limitar(descricao, 500));
        historico.setResponsavel(usuarioDaRequisicao());

        return repository.save(historico);
    }

    // Texto da coluna Registro: "#023 — Cabo elétrico 2,5 mm²".
    public static String identificar(Long id, String nome) {
        String numero = id == null ? "#---" : String.format("#%03d", id);
        return nome == null || nome.isBlank() ? numero : numero + " — " + nome.trim();
    }

    // Trecho "Campo: antes → depois" usado nas descrições de edição.
    public static String mudanca(String campo, Object antes, Object depois) {
        return campo + ": " + textoDoValor(antes) + " → " + textoDoValor(depois);
    }

    private static String textoDoValor(Object valor) {
        if (valor == null || valor.toString().isBlank()) {
            return "(vazio)";
        }
        if (valor instanceof Boolean ativo) {
            return ativo ? "Ativo" : "Inativo";
        }
        return valor.toString().trim();
    }

    @Transactional(readOnly = true)
    public Pagina consultar(
            String pesquisa,
            TipoEntidade tipo,
            AcaoHistorico acao,
            Long responsavelId,
            LocalDate dataInicial,
            LocalDate dataFinal,
            int pagina,
            int tamanho) {

        if (dataInicial != null && dataFinal != null && dataInicial.isAfter(dataFinal)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }

        String termo = normalizar(pesquisa);

        List<HistoricoAlteracao> todos = repository.findAllByOrderByDataHoraDescIdDesc();

        List<Responsavel> responsaveis = todos.stream()
                .map(HistoricoAlteracao::getResponsavel)
                .filter(Objects::nonNull)
                .map(usuario -> new Responsavel(usuario.getId(), usuario.getNome()))
                .distinct()
                .sorted(Comparator.comparing(Responsavel::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();

        List<ItemHistorico> encontrados = todos.stream()
                .filter(h -> tipo == null || h.getTipoEntidade() == tipo)
                .filter(h -> acao == null || h.getAcao() == acao)
                .filter(h -> responsavelId == null
                        || (h.getResponsavel() != null && responsavelId.equals(h.getResponsavel().getId())))
                .filter(h -> dataInicial == null || !h.getDataHora().toLocalDate().isBefore(dataInicial))
                .filter(h -> dataFinal == null || !h.getDataHora().toLocalDate().isAfter(dataFinal))
                .filter(h -> termo.isEmpty()
                        || normalizar(h.getRegistro() + " " + h.getDescricao()).contains(termo))
                .map(this::item)
                .toList();

        int tamanhoValido = Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO_PAGINA);
        int total = encontrados.size();
        int totalPaginas = Math.max(1, (total + tamanhoValido - 1) / tamanhoValido);
        int paginaValida = Math.min(Math.max(pagina, 1), totalPaginas);
        int inicio = (paginaValida - 1) * tamanhoValido;

        return new Pagina(
                encontrados.subList(inicio, Math.min(inicio + tamanhoValido, total)),
                total,
                paginaValida,
                totalPaginas,
                responsaveis);
    }

    private ItemHistorico item(HistoricoAlteracao h) {
        Usuario responsavel = h.getResponsavel();
        return new ItemHistorico(
                h.getId(),
                h.getDataHora(),
                h.getTipoEntidade().getTexto(),
                h.getTipoEntidade().name(),
                h.getEntidadeId(),
                h.getRegistro(),
                h.getAcao().getTexto(),
                h.getAcao().name(),
                h.getDescricao(),
                responsavel == null ? null : responsavel.getId(),
                responsavel == null ? "Sistema" : responsavel.getNome());
    }

    private Usuario usuarioDaRequisicao() {
        RequestAttributes atributos = RequestContextHolder.getRequestAttributes();
        if (atributos == null) {
            return null;
        }

        Object usuario = atributos.getAttribute(
                VerificadorDeAcesso.USUARIO_LOGADO, RequestAttributes.SCOPE_REQUEST);
        return usuario instanceof Usuario logado ? logado : null;
    }

    private static String limitar(String texto, int maximo) {
        String valor = texto == null ? "" : texto.trim();
        return valor.length() <= maximo ? valor : valor.substring(0, maximo - 1) + "…";
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
