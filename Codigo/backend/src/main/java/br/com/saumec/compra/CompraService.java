package br.com.saumec.compra;

import br.com.saumec.fornecedor.FornecedorRepository;
import br.com.saumec.historico.AcaoHistorico;
import br.com.saumec.historico.HistoricoService;
import br.com.saumec.historico.TipoEntidade;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.solicitacao.StatusSolicitacao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompraService {

    private final CompraRepository repository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final HistoricoService historicoService;

    public CompraService(
            CompraRepository repository,
            SolicitacaoRepository solicitacaoRepository,
            FornecedorRepository fornecedorRepository,
            HistoricoService historicoService
    ) {
        this.repository = repository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.historicoService = historicoService;
    }

    public List<Solicitacao> listarOrcamentosAprovados() {

        List<Solicitacao> aprovados = new ArrayList<>();

        for (Solicitacao solicitacao : solicitacaoRepository.findAll()) {

            if (!orcamentoAprovado(solicitacao)) {
                continue;
            }

            if (repository.existsBySolicitacaoId(solicitacao.getId())) {
                continue;
            }

            aprovados.add(solicitacao);
        }

        aprovados.sort((um, outro) -> outro.getId().compareTo(um.getId()));

        return aprovados;
    }


    @Transactional
    public Compra registrar(Compra compra) {

        if (compra.getSolicitacao() == null || compra.getSolicitacao().getId() == null) {
            throw new IllegalArgumentException("Selecione um orçamento aprovado.");
        }

        if (compra.getDataPedido() == null) {
            throw new IllegalArgumentException("O campo data do pedido é obrigatório.");
        }

        if (compra.getValorUnitarioFinal() == null || compra.getValorUnitarioFinal() <= 0) {
            throw new IllegalArgumentException("Informe um valor unitário final maior que zero.");
        }

        if (compra.getPrevisaoEntrega() == null) {
            throw new IllegalArgumentException("O campo previsão de entrega é obrigatório.");
        }

        if (compra.getPrevisaoEntrega().isBefore(compra.getDataPedido())) {
            throw new IllegalArgumentException("A previsão de entrega não pode ser anterior à data do pedido.");
        }

        Long idSolicitacao = compra.getSolicitacao().getId();

        Solicitacao solicitacao = solicitacaoRepository.findById(idSolicitacao)
                .orElseThrow(() -> new NoSuchElementException(
                        "Solicitacao " + idSolicitacao + " não encontrada."));

        if (repository.existsBySolicitacaoId(idSolicitacao)) {
            throw new IllegalArgumentException(
                    "Este orçamento já possui uma compra registrada.");
        }

        if (!orcamentoAprovado(solicitacao)) {
            throw new IllegalArgumentException(
                    "Só é possível registrar compra de um orçamento aprovado.");
        }

        boolean valorAcimaDoAprovado =
                compra.getValorUnitarioFinal() > solicitacao.getCotacao().getValor();

        if (valorAcimaDoAprovado && !preenchido(compra.getJustificativaDivergencia())) {
            throw new IllegalArgumentException(
                    "O campo justificativa da divergência é obrigatório quando o valor final é maior que o aprovado.");
        }

        if (!valorAcimaDoAprovado) {
            compra.setJustificativaDivergencia(null);
        }

        compra.setId(null);
        compra.setSolicitacao(solicitacao);
        compra.setValorTotal(compra.getValorUnitarioFinal() * solicitacao.getQuantidade());

        Long idFornecedor = solicitacao.getCotacao().getFornecedorId();
        compra.setFornecedor(idFornecedor == null ? null : fornecedorRepository.findById(idFornecedor).orElse(null));

        Compra compraSalva = repository.save(compra);

        compraSalva.setNumeroPedido(String.format(
                "PC-%d-%04d", LocalDate.now().getYear(), compraSalva.getId()));

        String statusAnterior = solicitacao.getStatus();
        solicitacao.setStatus(StatusSolicitacao.COMPRA_REALIZADA.getTexto());
        solicitacaoRepository.save(solicitacao);

        Compra registrada = repository.save(compraSalva);

        // Como no protótipo: "PC-2026-0001 — Cimento" / "Pedido registrado: 30 sacos, R$ 930,00".
        historicoService.registrar(TipoEntidade.COMPRA, registrada.getId(),
                registrada.getNumeroPedido() + " — " + solicitacao.getMaterial(),
                AcaoHistorico.CRIACAO,
                "Pedido registrado: " + solicitacao.getQuantidade()
                        + (solicitacao.getUnidade() == null ? "" : " " + solicitacao.getUnidade())
                        + ", " + String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", registrada.getValorTotal())
                        + " (solicitação " + HistoricoService.identificar(solicitacao.getId(), null)
                        + ", fornecedor " + solicitacao.getCotacao().getFornecedor() + ")");

        historicoService.registrar(TipoEntidade.SOLICITACAO, solicitacao.getId(),
                HistoricoService.identificar(solicitacao.getId(), solicitacao.getMaterial()),
                AcaoHistorico.EDICAO,
                HistoricoService.mudanca("Status", statusAnterior, solicitacao.getStatus()));

        return registrada;
    }


    private boolean orcamentoAprovado(Solicitacao solicitacao) {
        return StatusSolicitacao.APROVADO.getTexto().equals(solicitacao.getStatus())
                && solicitacao.getCotacao() != null
                && solicitacao.getCotacao().getValor() != null;
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
