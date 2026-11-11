package br.com.saumec.acompanhamento;

import br.com.saumec.kanban.EtapaKanban;
import br.com.saumec.orcamento.OrcamentoComercial;
import br.com.saumec.orcamento.OrcamentoComercialRepository;
import br.com.saumec.projeto.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** RF40: projeção de leitura; não altera projetos, prazos ou cartões. */
@Service
public class AcompanhamentoService {
    private final ProjetoOsRepository projetos;
    private final OrcamentoComercialRepository orcamentos;

    public AcompanhamentoService(ProjetoOsRepository projetos, OrcamentoComercialRepository orcamentos) {
        this.projetos = projetos;
        this.orcamentos = orcamentos;
    }

    public record Registro(String chave, Long projetoOsId, Long orcamentoId, String codigo,
            String nome, String cliente, String tipo, boolean ativo, String etapa,
            boolean etapaHerdada, LocalDate prazoPrevisto, LocalDate entregaEfetiva,
            String situacao, long diasAtraso) {}
    public record Pagina(List<Registro> registros, Map<String, Long> resumoPorEtapa,
            long semEtapa, long total, int pagina, int tamanho, int totalPaginas, LocalDate dataReferencia) {}

    @Transactional(readOnly = true)
    public Pagina listar(String busca, String etapa, String situacao, int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 100)
            throw new IllegalArgumentException("Página deve ser >= 0 e tamanho entre 1 e 100.");
        if (etapa != null && !etapa.isBlank() && !etapa.equals("Sem etapa")
                && Arrays.stream(EtapaKanban.values()).noneMatch(e -> e.getNome().equals(etapa)))
            throw new IllegalArgumentException("Etapa inválida.");
        if (situacao != null && !situacao.isBlank()
                && !Set.of("No prazo", "Atrasado", "Sem prazo").contains(situacao))
            throw new IllegalArgumentException("Situação inválida.");

        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        List<OrcamentoComercial> cards = orcamentos.findAllByOrderByCriadoEmDesc();
        Map<Long, List<OrcamentoComercial>> porProjeto = new HashMap<>();
        for (var card : cards) {
            if (card.getProjetoOs() != null)
                porProjeto.computeIfAbsent(card.getProjetoOs().getId(), id -> new ArrayList<>()).add(card);
        }
        List<Registro> registros = new ArrayList<>();
        for (ProjetoOs projeto : projetos.findAll()) {
            var vinculados = porProjeto.getOrDefault(projeto.getId(), List.of());
            boolean herdada = false;
            // A OS acompanha o fluxo do projeto pai, conforme I22.
            if (projeto.getTipo() == TipoProjetoOs.OS && projeto.getProjetoPai() != null) {
                var cardsDoPai = porProjeto.getOrDefault(projeto.getProjetoPai().getId(), List.of());
                if (!cardsDoPai.isEmpty()) { vinculados = cardsDoPai; herdada = true; }
            }
            if (vinculados.isEmpty()) registros.add(registro(projeto, null, herdada, hoje));
            else for (var card : vinculados) registros.add(registro(projeto, card, herdada, hoje));
        }
        for (var card : cards)
            if (card.getProjetoOs() == null) registros.add(registro(null, card, false, hoje));

        String termo = normalizar(busca);
        var base = registros.stream().filter(r -> normalizar(r.codigo() + " " + r.nome() + " " + r.cliente()).contains(termo))
                .filter(r -> situacao == null || situacao.isBlank() || r.situacao().equals(situacao)).toList();
        Map<String, Long> resumo = new LinkedHashMap<>();
        for (var e : EtapaKanban.values()) resumo.put(e.getNome(), base.stream().filter(r -> r.etapa().equals(e.getNome())).count());
        long semEtapa = base.stream().filter(r -> r.etapa().equals("Sem etapa")).count();
        var filtrados = base.stream().filter(r -> etapa == null || etapa.isBlank() || r.etapa().equals(etapa))
                .sorted(Comparator.comparing((Registro r) -> !r.situacao().equals("Atrasado"))
                        .thenComparing(Registro::prazoPrevisto, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Registro::codigo).thenComparing(Registro::chave)).toList();
        int totalPaginas = (int) Math.ceil((double) filtrados.size() / tamanho);
        int atual = Math.min(pagina, Math.max(0, totalPaginas - 1));
        int inicio = atual * tamanho;
        return new Pagina(filtrados.subList(inicio, Math.min(inicio + tamanho, filtrados.size())), resumo,
                semEtapa, filtrados.size(), atual, tamanho, totalPaginas, hoje);
    }

    private Registro registro(ProjetoOs p, OrcamentoComercial c, boolean herdada, LocalDate hoje) {
        LocalDate prazo = p == null ? null : p.getPrazoEntrega();
        LocalDate entrega = c == null ? null : c.getDataEntregaEfetiva();
        boolean encerrado = entrega != null || (c != null && "Garantia".equals(c.getEtapa()));
        long atraso = prazo == null || encerrado ? 0 : Math.max(0, ChronoUnit.DAYS.between(prazo, hoje));
        return new Registro((p == null ? "card" : "projeto-" + p.getId()) + "-" + (c == null ? "sem-card" : c.getId()),
                p == null ? null : p.getId(), c == null ? null : c.getId(),
                p == null ? "ORC-" + c.getId() : p.getCodigo(),
                p == null ? "Orçamento sem Projeto/OS" : p.getNome(),
                p == null ? c.getClienteNome() : p.getClienteNome(),
                p == null ? "ORCAMENTO" : p.getTipo().name(), p == null || p.isAtivo(),
                c == null ? "Sem etapa" : c.getEtapa(), herdada && c != null,
                prazo, entrega, prazo == null ? "Sem prazo" : atraso > 0 ? "Atrasado" : "No prazo", atraso);
    }

    private String normalizar(String valor) {
        return java.text.Normalizer.normalize(valor == null ? "" : valor.trim(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
