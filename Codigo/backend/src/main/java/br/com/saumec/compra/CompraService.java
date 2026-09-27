package br.com.saumec.compra;

import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompraService {

    private final CompraRepository repository;
    private final SolicitacaoRepository solicitacaoRepository;

    public CompraService(
            CompraRepository repository,
            SolicitacaoRepository solicitacaoRepository
    ) {
        this.repository = repository;
        this.solicitacaoRepository = solicitacaoRepository;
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
            throw new IllegalArgumentException("Selecione um orcamento aprovado.");
        }

        if (compra.getDataPedido() == null) {
            throw new IllegalArgumentException("O campo data do pedido e obrigatorio.");
        }

        if (compra.getValorUnitarioFinal() == null || compra.getValorUnitarioFinal() <= 0) {
            throw new IllegalArgumentException("Informe um valor unitario final maior que zero.");
        }

        if (compra.getPrevisaoEntrega() == null) {
            throw new IllegalArgumentException("O campo previsao de entrega e obrigatorio.");
        }

        Long idSolicitacao = compra.getSolicitacao().getId();

        Solicitacao solicitacao = solicitacaoRepository.findById(idSolicitacao)
                .orElseThrow(() -> new NoSuchElementException(
                        "Solicitacao " + idSolicitacao + " nao encontrada."));

        if (repository.existsBySolicitacaoId(idSolicitacao)) {
            throw new IllegalArgumentException(
                    "Este orcamento ja possui uma compra registrada.");
        }

        if (!orcamentoAprovado(solicitacao)) {
            throw new IllegalArgumentException(
                    "So e possivel registrar compra de um orcamento aprovado.");
        }

        boolean valorAcimaDoAprovado =
                compra.getValorUnitarioFinal() > solicitacao.getCotacao().getValor();

        if (valorAcimaDoAprovado && !preenchido(compra.getJustificativaDivergencia())) {
            throw new IllegalArgumentException(
                    "O campo justificativa da divergencia e obrigatorio quando o valor final e maior que o aprovado.");
        }

        if (!valorAcimaDoAprovado) {
            compra.setJustificativaDivergencia(null);
        }

        compra.setId(null);
        compra.setSolicitacao(solicitacao);
        compra.setValorTotal(compra.getValorUnitarioFinal() * solicitacao.getQuantidade());

        Compra compraSalva = repository.save(compra);

        compraSalva.setNumeroPedido(String.format(
                "PC-%d-%04d", LocalDate.now().getYear(), compraSalva.getId()));

        solicitacao.setStatus("Compra realizada");
        solicitacaoRepository.save(solicitacao);

        return repository.save(compraSalva);
    }


    private boolean orcamentoAprovado(Solicitacao solicitacao) {
        return "Aprovado".equals(solicitacao.getStatus()) && solicitacao.getCotacao() != null;
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
