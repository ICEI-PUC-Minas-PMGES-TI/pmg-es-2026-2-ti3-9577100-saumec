package br.com.saumec.recebimento;

import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.estoque.EstoqueService;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.solicitacao.StatusSolicitacao;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecebimentoService {

    private final CompraRepository compraRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final EstoqueService estoqueService;

    public RecebimentoService(
            CompraRepository compraRepository,
            SolicitacaoRepository solicitacaoRepository,
            EstoqueService estoqueService
    ) {
        this.compraRepository = compraRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.estoqueService = estoqueService;
    }

    public List<Compra> listarPendentes() {
        return compraRepository.findBySolicitacaoStatusOrderByPrevisaoEntregaAsc(
                StatusSolicitacao.COMPRA_REALIZADA.getTexto());
    }

    // Tudo ou nada: se a entrada no estoque falhar, o recebimento nao e gravado.
    @Transactional
    public Compra confirmar(Long idCompra, RecebimentoRequest recebimento) {
        Compra compra = compraRepository.findById(idCompra)
                .orElseThrow(() -> new NoSuchElementException(
                        "Compra " + idCompra + " não encontrada."));

        Solicitacao solicitacao = compra.getSolicitacao();

        if (solicitacao == null) {
            throw new IllegalArgumentException("A compra não possui solicitação vinculada.");
        }

        if (!StatusSolicitacao.COMPRA_REALIZADA.getTexto().equals(solicitacao.getStatus())) {
            throw new IllegalStateException("Esta compra não está pendente de recebimento.");
        }

        if (recebimento.getQuantidadeRecebida() == null
                || recebimento.getQuantidadeRecebida() <= 0) {
            throw new IllegalArgumentException("Informe uma quantidade recebida maior que zero.");
        }

        if (!recebimento.getQuantidadeRecebida().equals(solicitacao.getQuantidade())
                && !preenchido(recebimento.getObservacao())) {
            throw new IllegalArgumentException(
                    "Informe uma observação quando a quantidade recebida for diferente da pedida.");
        }

        compra.setQuantidadeRecebida(recebimento.getQuantidadeRecebida());
        compra.setDataRecebimento(LocalDate.now());
        compra.setStatusRecebimento(StatusSolicitacao.ENTREGUE.getTexto());
        compra.setObservacaoRecebimento(recebimento.getObservacao());

        solicitacao.setStatus(StatusSolicitacao.ENTREGUE.getTexto());
        solicitacaoRepository.save(solicitacao);

        estoqueService.registrarEntrada(
                solicitacao,
                recebimento.getQuantidadeRecebida(),
                "Recebimento do pedido " + compra.getNumeroPedido());

        return compraRepository.save(compra);
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
