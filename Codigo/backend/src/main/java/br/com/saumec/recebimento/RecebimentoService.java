package br.com.saumec.recebimento;

import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.estoque.EstoqueItem;
import br.com.saumec.estoque.EstoqueItemRepository;
import br.com.saumec.estoque.EstoqueService;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecebimentoService {

    private final CompraRepository compraRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final EstoqueItemRepository estoqueRepository;
    private final EstoqueService estoqueService;

    public RecebimentoService(
            CompraRepository compraRepository,
            SolicitacaoRepository solicitacaoRepository,
            EstoqueItemRepository estoqueRepository,
            EstoqueService estoqueService
    ) {
        this.compraRepository = compraRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.estoqueRepository = estoqueRepository;
        this.estoqueService = estoqueService;
    }

    public List<Compra> listarPendentes() {
        return compraRepository.findBySolicitacaoStatusOrderByPrevisaoEntregaAsc(
                "Compra realizada");
    }

    @Transactional
    public Compra confirmar(Long idCompra, RecebimentoRequest recebimento) {
        Compra compra = compraRepository.findById(idCompra)
                .orElseThrow(() -> new NoSuchElementException(
                        "Compra " + idCompra + " nao encontrada."));

        Solicitacao solicitacao = compra.getSolicitacao();

        if (solicitacao == null) {
            throw new IllegalArgumentException("A compra nao possui solicitacao vinculada.");
        }

        if (!"Compra realizada".equals(solicitacao.getStatus())) {
            throw new IllegalArgumentException("Esta compra nao esta pendente de recebimento.");
        }

        if (recebimento.getQuantidadeRecebida() == null
                || recebimento.getQuantidadeRecebida() <= 0) {
            throw new IllegalArgumentException("Informe uma quantidade recebida maior que zero.");
        }

        if (!recebimento.getQuantidadeRecebida().equals(solicitacao.getQuantidade())
                && !preenchido(recebimento.getObservacao())) {
            throw new IllegalArgumentException(
                    "Informe uma observacao quando a quantidade recebida for diferente da pedida.");
        }

        compra.setQuantidadeRecebida(recebimento.getQuantidadeRecebida());
        compra.setDataRecebimento(LocalDate.now());
        compra.setStatusRecebimento("Entregue");
        compra.setObservacaoRecebimento(recebimento.getObservacao());

        solicitacao.setStatus("Entregue");
        solicitacaoRepository.save(solicitacao);

        registrarEntradaEstoque(solicitacao, recebimento.getQuantidadeRecebida());

        estoqueService.registrarEntrada(
                solicitacao.getMaterial(),
                recebimento.getQuantidadeRecebida(),
                "Recebimento do pedido " + compra.getNumeroPedido());

        return compraRepository.save(compra);
    }

    private void registrarEntradaEstoque(Solicitacao solicitacao, Integer quantidadeRecebida) {
        EstoqueItem item = estoqueRepository
                .findByMaterialIgnoreCaseAndUnidadeIgnoreCase(
                        solicitacao.getMaterial(),
                        solicitacao.getUnidade())
                .orElseGet(EstoqueItem::new);

        item.setMaterial(solicitacao.getMaterial());
        item.setCategoria(solicitacao.getCategoria());
        item.setUnidade(solicitacao.getUnidade());
        item.setQuantidade((item.getQuantidade() == null ? 0 : item.getQuantidade())
                + quantidadeRecebida);

        estoqueRepository.save(item);
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
