package br.com.saumec.recebimento;

import br.com.saumec.compra.Compra;
import br.com.saumec.compra.CompraRepository;
import br.com.saumec.estoque.EstoqueService;
import br.com.saumec.historico.AcaoHistorico;
import br.com.saumec.historico.HistoricoService;
import br.com.saumec.historico.TipoEntidade;
import br.com.saumec.solicitacao.Solicitacao;
import br.com.saumec.solicitacao.SolicitacaoRepository;
import br.com.saumec.solicitacao.StatusSolicitacao;
import br.com.saumec.usuario.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecebimentoService {

    // Tamanho da coluna observacaoRecebimento da compra (padrão do JPA).
    // A descrição completa da divergência fica na DivergenciaRecebimento.
    private static final int TAMANHO_OBSERVACAO_COMPRA = 255;

    private final CompraRepository compraRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final EstoqueService estoqueService;
    private final DivergenciaRecebimentoRepository divergenciaRepository;
    private final HistoricoService historicoService;

    public RecebimentoService(
            CompraRepository compraRepository,
            SolicitacaoRepository solicitacaoRepository,
            EstoqueService estoqueService,
            DivergenciaRecebimentoRepository divergenciaRepository,
            HistoricoService historicoService
    ) {
        this.compraRepository = compraRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.estoqueService = estoqueService;
        this.divergenciaRepository = divergenciaRepository;
        this.historicoService = historicoService;
    }

    public List<Compra> listarPendentes() {
        return compraRepository.findBySolicitacaoStatusOrderByPrevisaoEntregaAsc(
                StatusSolicitacao.COMPRA_REALIZADA.getTexto());
    }

    // Sem usuário logado (testes e tarefas internas) a divergência fica sem responsável.
    @Transactional
    public Compra confirmar(Long idCompra, RecebimentoRequest recebimento) {
        return confirmar(idCompra, recebimento, null);
    }

    // Tudo ou nada: se a entrada no estoque falhar, o recebimento nao e gravado.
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

        if (recebimento == null
                || recebimento.getQuantidadeRecebida() == null
                || recebimento.getQuantidadeRecebida() < 0) {
            throw new IllegalArgumentException("Informe uma quantidade recebida igual ou maior que zero.");
        }

        int recebida = recebimento.getQuantidadeRecebida();
        Integer pedida = solicitacao.getQuantidade();
        boolean quantidadeDiferente = pedida == null || recebida != pedida;

        // Quantidade diferente sem tipo informado conta como quantidade incorreta.
        TipoDivergencia tipo = recebimento.getTipo();
        if (tipo == null && quantidadeDiferente) {
            tipo = TipoDivergencia.QUANTIDADE_INCORRETA;
        }

        String descricao = preenchido(recebimento.getDescricaoDivergencia())
                ? recebimento.getDescricaoDivergencia().trim()
                : null;

        if (tipo != null && descricao == null) {
            throw new IllegalArgumentException("Descreva a divergência informada no recebimento.");
        }

        if (descricao != null && descricao.length() > DivergenciaRecebimento.TAMANHO_DESCRICAO) {
            throw new IllegalArgumentException("A descrição da divergência deve ter no máximo "
                    + DivergenciaRecebimento.TAMANHO_DESCRICAO + " caracteres.");
        }

        if (tipo == TipoDivergencia.QUANTIDADE_INCORRETA && !quantidadeDiferente) {
            throw new IllegalArgumentException("A quantidade recebida é igual à pedida. "
                    + "Corrija a quantidade ou escolha outro tipo de divergência.");
        }

        if (recebida == 0 && tipo != TipoDivergencia.ITEM_INCORRETO) {
            throw new IllegalArgumentException(
                    "Quantidade zero só pode ser registrada quando o item recebido está incorreto.");
        }

        if (tipo != null) {
            DivergenciaRecebimento divergencia = new DivergenciaRecebimento();
            divergencia.setCompra(compra);
            divergencia.setTipo(tipo);
            divergencia.setQuantidadePedida(pedida == null ? 0 : pedida);
            divergencia.setQuantidadeRecebida(recebida);
            divergencia.setDescricao(descricao);
            divergencia.setDataHora(LocalDateTime.now());
            divergencia.setResponsavel(responsavel);
            divergenciaRepository.save(divergencia);
        }

        // Item incorreto sem nenhuma unidade aproveitável: a divergência fica
        // gravada e a compra continua pendente, aguardando a reposição do fornecedor.
        if (recebida == 0) {
            return compra;
        }

        compra.setQuantidadeRecebida(recebida);
        compra.setDataRecebimento(LocalDate.now());
        compra.setStatusRecebimento(StatusSolicitacao.ENTREGUE.getTexto());
        compra.setObservacaoRecebimento(limitar(
                descricao != null ? descricao : recebimento.getObservacao(),
                TAMANHO_OBSERVACAO_COMPRA));

        solicitacao.setStatus(StatusSolicitacao.ENTREGUE.getTexto());
        solicitacaoRepository.save(solicitacao);

        estoqueService.registrarEntrada(
                solicitacao,
                recebida,
                "Recebimento do pedido " + compra.getNumeroPedido());

        Compra salva = compraRepository.save(compra);

        historicoService.registrar(TipoEntidade.COMPRA, salva.getId(),
                HistoricoService.identificar(salva.getId(), solicitacao.getMaterial()),
                AcaoHistorico.EDICAO,
                "Recebimento confirmado: " + recebida + " de " + (pedida == null ? "?" : pedida)
                        + unidade(solicitacao)
                        + (tipo == null ? "" : ". Divergência: " + tipo.getDescricao()));

        return salva;
    }

    @Transactional(readOnly = true)
    public List<DivergenciaRecebimento> listarDivergencias(Long idCompra) {
        if (!compraRepository.existsById(idCompra)) {
            throw new NoSuchElementException("Compra " + idCompra + " não encontrada.");
        }
        return divergenciaRepository.findByCompra_IdOrderByDataHoraDescIdDesc(idCompra);
    }

    private String unidade(Solicitacao solicitacao) {
        String unidade = solicitacao.getUnidade();
        if (!preenchido(unidade) && solicitacao.getMaterialCatalogo() != null) {
            unidade = solicitacao.getMaterialCatalogo().getUnidadeMedida();
        }
        return preenchido(unidade) ? " " + unidade.trim() : "";
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

    private String limitar(String texto, int maximo) {
        if (!preenchido(texto)) {
            return null;
        }
        String valor = texto.trim();
        return valor.length() <= maximo ? valor : valor.substring(0, maximo - 1) + "…";
    }

}
