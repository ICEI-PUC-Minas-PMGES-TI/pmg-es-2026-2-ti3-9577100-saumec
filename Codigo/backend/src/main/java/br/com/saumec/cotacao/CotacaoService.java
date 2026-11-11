package br.com.saumec.cotacao;

import br.com.saumec.fornecedor.Fornecedor;
import br.com.saumec.fornecedor.FornecedorRepository;
import br.com.saumec.historico.AcaoHistorico;
import br.com.saumec.historico.HistoricoService;
import br.com.saumec.historico.TipoEntidade;
import br.com.saumec.solicitacao.Cotacao;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.solicitacao.StatusSolicitacao;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CotacaoService {

    private final PropostaFornecedorRepository repository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final HistoricoService historicoService;

    public CotacaoService(
            PropostaFornecedorRepository repository,
            SolicitacaoRepository solicitacaoRepository,
            FornecedorRepository fornecedorRepository,
            HistoricoService historicoService
    ) {
        this.repository = repository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.historicoService = historicoService;
    }

    public List<PropostaFornecedor> listar(Long idSolicitacao) {
        buscarSolicitacao(idSolicitacao);
        return repository.findBySolicitacao_IdOrderByValorUnitarioAsc(idSolicitacao);
    }

    // Registra a cotacao de um fornecedor e deixa a solicitacao como "Cotado".
    @Transactional
    public PropostaFornecedor registrar(Long idSolicitacao, PropostaFornecedor dados) {
        Solicitacao solicitacao = buscarSolicitacao(idSolicitacao);

        if (!StatusSolicitacao.deTexto(solicitacao.getStatus()).aceitaCotacao()) {
            throw new IllegalStateException("A solicitação está como \""
                    + solicitacao.getStatus() + "\" e não pode mais receber cotação.");
        }

        if (dados.getFornecedor() == null || dados.getFornecedor().getId() == null) {
            throw new IllegalArgumentException("Selecione o fornecedor da cotação.");
        }

        Fornecedor fornecedor = fornecedorRepository.findById(dados.getFornecedor().getId())
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));

        if (!fornecedor.isAtivo()) {
            throw new IllegalArgumentException("O fornecedor " + fornecedor.getNome() + " está inativo.");
        }

        if (dados.getValorUnitario() == null || dados.getValorUnitario() <= 0) {
            throw new IllegalArgumentException("Informe um valor unitário maior que zero.");
        }

        if (dados.getPrazoEntrega() == null || dados.getPrazoEntrega() < 0) {
            throw new IllegalArgumentException("Informe o prazo de entrega em dias.");
        }

        if (dados.getCondicaoPagamento() == null || dados.getCondicaoPagamento().isBlank()) {
            throw new IllegalArgumentException("O campo condição de pagamento é obrigatório.");
        }

        if (dados.getValidade() != null && dados.getValidade().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A validade da proposta não pode estar no passado.");
        }

        dados.setId(null);
        dados.setSolicitacao(solicitacao);
        dados.setFornecedor(fornecedor);
        dados.setDataCotacao(LocalDate.now());
        dados.setAprovada(false);

        String statusAnterior = solicitacao.getStatus();
        solicitacao.setStatus(StatusSolicitacao.COTADO.getTexto());
        solicitacaoRepository.save(solicitacao);

        PropostaFornecedor salva = repository.save(dados);

        String descricao = "Proposta do fornecedor " + fornecedor.getNome() + " registrada";
        if (!StatusSolicitacao.COTADO.getTexto().equals(statusAnterior)) {
            descricao += "; " + HistoricoService.mudanca(
                    "Status", statusAnterior, StatusSolicitacao.COTADO.getTexto());
        }
        historicoService.registrar(TipoEntidade.SOLICITACAO, solicitacao.getId(),
                HistoricoService.identificar(solicitacao.getId(), solicitacao.getMaterial()),
                AcaoHistorico.EDICAO, descricao);

        return salva;
    }

    // Aprova uma das cotacoes: ela vira a cotacao da solicitacao e libera a compra.
    @Transactional
    public Solicitacao aprovar(Long idSolicitacao, Long idProposta) {
        Solicitacao solicitacao = buscarSolicitacao(idSolicitacao);

        if (!StatusSolicitacao.deTexto(solicitacao.getStatus()).aceitaAprovacao()) {
            throw new IllegalStateException("Só é possível aprovar cotação de solicitação"
                    + " com status \"Cotado\" ou \"Aguardando aprovação\".");
        }

        PropostaFornecedor escolhida = repository.findById(idProposta)
                .filter(proposta -> idSolicitacao.equals(proposta.getSolicitacaoId()))
                .orElseThrow(() -> new NoSuchElementException("Cotação " + idProposta
                        + " não encontrada para a solicitação " + idSolicitacao + "."));

        for (PropostaFornecedor proposta : repository.findBySolicitacao_IdOrderByValorUnitarioAsc(idSolicitacao)) {
            proposta.setAprovada(proposta.getId().equals(idProposta));
            repository.save(proposta);
        }

        Cotacao aprovada = new Cotacao();
        aprovada.setFornecedorId(escolhida.getFornecedor().getId());
        aprovada.setFornecedor(escolhida.getFornecedor().getNome());
        aprovada.setValor(escolhida.getValorUnitario());
        aprovada.setPrazoEntrega(escolhida.getPrazoEntrega());
        aprovada.setCondicaoPagamento(escolhida.getCondicaoPagamento());
        aprovada.setObservacao(escolhida.getObservacao());
        aprovada.setDataAprovacao(LocalDate.now());

        String statusAnterior = solicitacao.getStatus();
        solicitacao.setCotacao(aprovada);
        solicitacao.setStatus(StatusSolicitacao.APROVADO.getTexto());

        Solicitacao salva = solicitacaoRepository.save(solicitacao);

        historicoService.registrar(TipoEntidade.SOLICITACAO, salva.getId(),
                HistoricoService.identificar(salva.getId(), salva.getMaterial()),
                AcaoHistorico.EDICAO,
                HistoricoService.mudanca("Status", statusAnterior, salva.getStatus())
                        + "; cotação do fornecedor " + aprovada.getFornecedor() + " aprovada");

        return salva;
    }

    private Solicitacao buscarSolicitacao(Long id) {
        return solicitacaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Solicitação " + id + " não encontrada."));
    }

}
