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
import br.com.saumec.usuario.Usuario;

@Service
public class RecebimentoService {

    private final CompraRepository compraRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final EstoqueService estoqueService;
    private final DivergenciaRecebimentoRepository divergenciaRepository;

    public RecebimentoService(
            CompraRepository compraRepository,
            SolicitacaoRepository solicitacaoRepository,
            EstoqueService estoqueService,
            DivergenciaRecebimentoRepository divergenciaRepository
    ) {
        this.compraRepository = compraRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.estoqueService = estoqueService;
        this.divergenciaRepository = divergenciaRepository;
    }

    public List<Compra> listarPendentes() {
        return compraRepository.findBySolicitacaoStatusOrderByPrevisaoEntregaAsc(
                StatusSolicitacao.COMPRA_REALIZADA.getTexto());
    }

    // Tudo ou nada: se a entrada no estoque falhar, o recebimento nao e gravado.
    @Transactional
    public Compra confirmar(Long idCompra, RecebimentoRequest recebimento) {
        return confirmar(idCompra, recebimento, null);
    }

    @Transactional
    public Compra confirmar(Long idCompra, RecebimentoRequest recebimento, Usuario responsavel) {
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

        if (recebimento.getQuantidadeRecebida() == null || recebimento.getQuantidadeRecebida() < 0) {
            throw new IllegalArgumentException("Informe uma quantidade recebida igual ou maior que zero.");
        }

        Integer pedida = solicitacao.getQuantidade();
        TipoDivergencia tipo = recebimento.getTipo();
        boolean quantidadeDiferente = !recebimento.getQuantidadeRecebida().equals(pedida);
        if (tipo == null && quantidadeDiferente) tipo = TipoDivergencia.QUANTIDADE_INCORRETA;
        if (tipo != null && !preenchido(recebimento.getDescricaoDivergencia())) {
            throw new IllegalArgumentException(
                    "Descreva a divergência informada no recebimento.");
        }

        if (recebimento.getQuantidadeRecebida() == 0 && tipo != TipoDivergencia.ITEM_INCORRETO) {
            throw new IllegalArgumentException("Quantidade zero só pode ser registrada quando o item recebido está incorreto.");
        }

        if (tipo != null) {
            DivergenciaRecebimento divergencia = new DivergenciaRecebimento();
            divergencia.setCompra(compra);
            divergencia.setTipo(tipo);
            divergencia.setQuantidadePedida(pedida);
            divergencia.setQuantidadeRecebida(recebimento.getQuantidadeRecebida());
            divergencia.setDescricao(recebimento.getDescricaoDivergencia().trim());
            divergencia.setDataHora(java.time.LocalDateTime.now());
            divergencia.setResponsavel(responsavel);
            divergenciaRepository.save(divergencia);
        }

        // Item incorreto sem nenhuma quantidade aproveitável mantém a compra pendente.
        if (recebimento.getQuantidadeRecebida() == 0) return compra;

        compra.setQuantidadeRecebida(recebimento.getQuantidadeRecebida());
        compra.setDataRecebimento(LocalDate.now());
        compra.setStatusRecebimento(StatusSolicitacao.ENTREGUE.getTexto());
        compra.setObservacaoRecebimento(preenchido(recebimento.getDescricaoDivergencia())
                ? recebimento.getDescricaoDivergencia() : recebimento.getObservacao());

        solicitacao.setStatus(StatusSolicitacao.ENTREGUE.getTexto());
        solicitacaoRepository.save(solicitacao);

        estoqueService.registrarEntrada(
                solicitacao,
                recebimento.getQuantidadeRecebida(),
                "Recebimento do pedido " + compra.getNumeroPedido());

        return compraRepository.save(compra);
    }

    @Transactional(readOnly = true)
    public List<DivergenciaRecebimento> listarDivergencias(Long idCompra) {
        if (!compraRepository.existsById(idCompra)) throw new NoSuchElementException("Compra " + idCompra + " não encontrada.");
        return divergenciaRepository.findByCompraIdOrderByDataHoraDesc(idCompra);
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
