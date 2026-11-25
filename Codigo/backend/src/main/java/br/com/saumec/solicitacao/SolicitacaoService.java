package br.com.saumec.solicitacao;

import br.com.saumec.historico.AcaoHistorico;
import br.com.saumec.historico.HistoricoService;
import br.com.saumec.historico.TipoEntidade;
import br.com.saumec.notificacao.NotificacaoService;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.usuario.Usuario;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import java.util.Set;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SolicitacaoService {

    private final SolicitacaoRepository repository;
    private final MaterialCatalogoRepository materialRepository;
    private final ProjetoOsRepository projetoRepository;
    private final HistoricoService historicoService;
    private final NotificacaoService notificacaoService;

    public SolicitacaoService(
            SolicitacaoRepository repository,
            MaterialCatalogoRepository materialRepository,
            ProjetoOsRepository projetoRepository,
            HistoricoService historicoService,
            NotificacaoService notificacaoService) {

        this.repository = repository;
        this.materialRepository = materialRepository;
        this.projetoRepository = projetoRepository;
        this.historicoService = historicoService;
        this.notificacaoService = notificacaoService;
    }

    // Comprador e Administrador veem a fila inteira; os demais, so as proprias.
    public List<Solicitacao> listar(
            Usuario usuarioLogado,
            String pesquisa,
            String status,
            String prioridade,
            String setorProjeto,
            LocalDate dataInicial,
            LocalDate dataFinal) {

        List<Solicitacao> solicitacoes = veTodas(usuarioLogado)
                ? repository.findAll()
                : repository.findBySolicitanteId(usuarioLogado.getId());

        List<Solicitacao> encontradas = new ArrayList<>();

        for (Solicitacao solicitacao : solicitacoes) {

            if (!combinaComPesquisa(solicitacao, pesquisa)) {
                continue;
            }

            if (preenchido(status) && !status.equals(solicitacao.getStatus())) {
                continue;
            }

            if (preenchido(prioridade) && !prioridade.equals(solicitacao.getPrioridade())) {
                continue;
            }

            if (preenchido(setorProjeto) && !setorProjeto.equals(solicitacao.getSetorProjeto())) {
                continue;
            }

            LocalDate dataDaSolicitacao = solicitacao.getDataSolicitacao();

            if (dataInicial != null
                    && (dataDaSolicitacao == null || dataDaSolicitacao.isBefore(dataInicial))) {
                continue;
            }

            if (dataFinal != null
                    && (dataDaSolicitacao == null || dataDaSolicitacao.isAfter(dataFinal))) {
                continue;
            }

            encontradas.add(solicitacao);
        }

        encontradas.sort((uma, outra) -> outra.getId().compareTo(uma.getId()));

        return encontradas;
    }

    public Solicitacao buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Solicitação " + id + " não encontrada."));
    }

    // Quem nao e Comprador nem Administrador so pode abrir as proprias solicitacoes.
    public Solicitacao buscarPorId(Long id, Usuario usuarioLogado) {
        Solicitacao solicitacao = buscarPorId(id);

        if (!veTodas(usuarioLogado)
                && !solicitacao.getSolicitante().getId().equals(usuarioLogado.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você só pode consultar as suas próprias solicitações.");
        }

        return solicitacao;
    }

    // Transacional: se a notificação aos compradores falhar, a solicitação
    // também não é gravada (UC43 FE1).
    @Transactional
    public Solicitacao criar(Usuario usuarioLogado, Solicitacao solicitacao) {

        if (solicitacao.getMaterialCatalogo() == null || solicitacao.getMaterialCatalogo().getId() == null) {
            throw new IllegalArgumentException("Selecione o material no catálogo.");
        }

        MaterialCatalogo material = materialRepository.findById(solicitacao.getMaterialCatalogo().getId())
                .orElseThrow(() -> new IllegalArgumentException("Material não encontrado no catálogo."));

        if (!material.isAtivo()) {
            throw new IllegalArgumentException("O material " + material.getNome() + " está inativo no catálogo.");
        }

        // Nome, categoria e unidade vem sempre do catalogo.
        solicitacao.setMaterialCatalogo(material);
        solicitacao.setMaterial(material.getNome());
        solicitacao.setCategoria(material.getCategoria());
        solicitacao.setUnidade(material.getUnidadeMedida());

        if (solicitacao.getProjetoOs() == null || solicitacao.getProjetoOs().getId() == null) {
            throw new IllegalArgumentException("Selecione um Projeto/OS cadastrado.");
        }
        ProjetoOs projeto = projetoRepository.findById(solicitacao.getProjetoOs().getId())
                .orElseThrow(() -> new IllegalArgumentException("Projeto/OS não encontrado."));
        if (!projeto.isAtivo()) throw new IllegalArgumentException("O Projeto/OS selecionado está inativo.");
        solicitacao.setProjetoOs(projeto);
        // Mantém exibição e filtros existentes; o vínculo real é o ID acima.
        solicitacao.setSetorProjeto(projeto.getCodigo() + " — " + projeto.getNome());
        exigir(solicitacao.getPrioridade(), "prioridade");
        if (!Set.of("Baixa", "Média", "Alta").contains(solicitacao.getPrioridade())) {
            throw new IllegalArgumentException("Selecione uma prioridade válida.");
        }
        exigir(solicitacao.getJustificativa(), "justificativa");

        if (solicitacao.getQuantidade() == null || solicitacao.getQuantidade() <= 0) {
            throw new IllegalArgumentException("Informe uma quantidade maior que zero.");
        }

        if (solicitacao.getDataNecessidade() == null) {
            throw new IllegalArgumentException("O prazo desejado é obrigatório.");
        }

        if (solicitacao.getDataNecessidade().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("O prazo desejado não pode estar no passado.");
        }

        solicitacao.setId(null);

        // O solicitante vem do token, e nao do frontend.
        solicitacao.setSolicitante(usuarioLogado);

        solicitacao.setStatus(StatusSolicitacao.PENDENTE.getTexto());
        solicitacao.setDataSolicitacao(LocalDate.now());
        solicitacao.setCotacao(null);

        if (!preenchido(solicitacao.getDescricao())) {
            solicitacao.setDescricao(solicitacao.getJustificativa());
        }

        Solicitacao salva = repository.save(solicitacao);

        historicoService.registrar(TipoEntidade.SOLICITACAO, salva.getId(),
                HistoricoService.identificar(salva.getId(), salva.getMaterial()),
                AcaoHistorico.CRIACAO, "Solicitação criada com status " + salva.getStatus());

        // RF23 (T7): avisa os compradores da nova solicitação.
        notificacaoService.notificarNovaSolicitacao(salva);

        return salva;
    }

    // Mudanca manual de status. As mudancas do fluxo (cotacao, aprovacao,
    // compra e recebimento) sao feitas pelos servicos de cada etapa.
    public Solicitacao atualizarStatus(Long id, String novoStatus) {

        exigir(novoStatus, "status");

        Solicitacao solicitacao = buscarPorId(id);

        StatusSolicitacao atual = StatusSolicitacao.deTexto(solicitacao.getStatus());
        StatusSolicitacao novo = StatusSolicitacao.deTexto(novoStatus);

        if (!atual.podeMudarManualmentePara(novo)) {
            throw new IllegalStateException("Não é possível mudar o status de \""
                    + atual.getTexto() + "\" para \"" + novo.getTexto() + "\".");
        }

        solicitacao.setStatus(novo.getTexto());

        Solicitacao salva = repository.save(solicitacao);

        historicoService.registrar(TipoEntidade.SOLICITACAO, salva.getId(),
                HistoricoService.identificar(salva.getId(), salva.getMaterial()),
                AcaoHistorico.EDICAO, HistoricoService.mudanca("Status", atual.getTexto(), novo.getTexto()));

        return salva;
    }

    public static boolean veTodas(Usuario usuario) {
        String grupo = usuario.getGrupo() == null ? "" : usuario.getGrupo().getNome();
        return "Comprador".equals(grupo) || "Administrador".equals(grupo);
    }

    private boolean combinaComPesquisa(Solicitacao solicitacao, String pesquisa) {

        if (!preenchido(pesquisa)) {
            return true;
        }

        String texto = pesquisa.toLowerCase().trim();

        return String.valueOf(solicitacao.getId()).contains(texto)
                || textoSeguro(solicitacao.getMaterial()).contains(texto)
                || textoSeguro(solicitacao.getSolicitante().getNome()).contains(texto);
    }

    private String textoSeguro(String texto) {
        return texto == null ? "" : texto.toLowerCase();
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

    private void exigir(String valor, String nomeDoCampo) {
        if (!preenchido(valor)) {
            throw new IllegalArgumentException("O campo " + nomeDoCampo + " é obrigatório.");
        }
    }

}
