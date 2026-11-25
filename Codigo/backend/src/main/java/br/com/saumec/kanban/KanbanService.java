package br.com.saumec.kanban;

import br.com.saumec.historico.AcaoHistorico;
import br.com.saumec.historico.HistoricoService;
import br.com.saumec.historico.TipoEntidade;
import br.com.saumec.orcamento.DesfechoOrcamento;
import br.com.saumec.orcamento.DesfechoOrcamentoRequest;
import br.com.saumec.orcamento.OrcamentoComercial;
import br.com.saumec.orcamento.OrcamentoComercialRepository;
import br.com.saumec.orcamento.OrcamentoComercialService;
import br.com.saumec.prazo.PrazoInternoRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.usuario.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KanbanService {

    private final OrcamentoComercialRepository orcamentoRepository;
    private final OrcamentoComercialService orcamentoService;
    private final MudancaEtapaRepository mudancaRepository;
    private final ProjetoOsRepository projetoRepository;
    private final PrazoInternoRepository prazoRepository;
    private final HistoricoService historicoService;

    public KanbanService(
            OrcamentoComercialRepository orcamentoRepository,
            OrcamentoComercialService orcamentoService,
            MudancaEtapaRepository mudancaRepository,
            ProjetoOsRepository projetoRepository,
            PrazoInternoRepository prazoRepository,
            HistoricoService historicoService
    ) {
        this.orcamentoRepository = orcamentoRepository;
        this.orcamentoService = orcamentoService;
        this.mudancaRepository = mudancaRepository;
        this.projetoRepository = projetoRepository;
        this.prazoRepository = prazoRepository;
        this.historicoService = historicoService;
    }

    @Transactional(readOnly = true)
    public List<CartaoKanban> listar() {
        return orcamentoRepository.findAllByOrderByCriadoEmDesc().stream()
                .map(this::cartao)
                .toList();
    }

    @Transactional(readOnly = true)
    public CartaoKanban buscar(Long id) {
        return cartao(buscarOrcamento(id));
    }

    @Transactional(readOnly = true)
    public List<MudancaEtapa> historico(Long id) {
        buscarOrcamento(id);
        return mudancaRepository.findByOrcamentoIdOrderByDataHoraAsc(id);
    }

    @Transactional
    public CartaoKanban atualizarDesfecho(Long id, DesfechoOrcamentoRequest dados) {
        return cartao(orcamentoService.atualizarDesfecho(id, dados));
    }

    // Grava só os campos da etapa em que o card está; os das outras etapas são ignorados.
    @Transactional
    public CartaoKanban salvarDados(Long id, DadosEtapaRequest dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Informe os dados da etapa.");
        }

        OrcamentoComercial orcamento = buscarOrcamento(id);

        switch (EtapaKanban.peloNome(orcamento.getEtapa())) {
            case VENDA -> {
                String contrato = dados.numeroContrato() == null ? "" : dados.numeroContrato().trim();
                if (contrato.length() > 60) {
                    throw new IllegalArgumentException("O número do contrato deve ter até 60 caracteres.");
                }
                if (dados.valorVenda() != null && dados.valorVenda().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("O valor da venda deve ser maior que zero.");
                }
                if (dados.valorVenda() != null && dados.valorVenda().scale() > 2) {
                    throw new IllegalArgumentException("O valor da venda deve ter no máximo duas casas decimais.");
                }
                if (dados.dataEntregaAcordada() != null
                        && dados.dataEntregaAcordada().isBefore(orcamento.getCriadoEm().toLocalDate())) {
                    throw new IllegalArgumentException("A data de entrega acordada não pode ser anterior ao orçamento.");
                }
                orcamento.setNumeroContrato(contrato.isEmpty() ? null : contrato);
                orcamento.setValorVenda(dados.valorVenda());
                orcamento.setDataEntregaAcordada(dados.dataEntregaAcordada());
            }
            case PROJETO -> {
                ProjetoOs projeto = null;
                if (dados.projetoOsId() != null) {
                    projeto = projetoRepository.findById(dados.projetoOsId())
                            .orElseThrow(() -> new IllegalArgumentException("Projeto/OS não encontrado."));
                    if (!projeto.isAtivo()) {
                        throw new IllegalArgumentException("O Projeto/OS selecionado está inativo.");
                    }
                }
                orcamento.setProjetoOs(projeto);
            }
            case ENTREGA -> {
                if (dados.dataEntregaEfetiva() != null && dados.dataEntregaEfetiva().isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException("A data da entrega não pode estar no futuro.");
                }
                orcamento.setDataEntregaEfetiva(dados.dataEntregaEfetiva());
            }
            default -> throw new IllegalArgumentException(
                    "A etapa " + orcamento.getEtapa() + " não tem campos para preencher no Kanban.");
        }

        return cartao(orcamentoRepository.save(orcamento));
    }

    @Transactional
    public CartaoKanban avancar(Long id, Usuario responsavel) {
        OrcamentoComercial orcamento = orcamentoRepository.findOneById(id)
                .orElseThrow(() -> new NoSuchElementException("Card " + id + " não encontrado no Kanban."));
        if (orcamento.getDesfecho() == DesfechoOrcamento.PERDIDO) {
            throw new IllegalStateException("Reabra o orçamento perdido para continuar.");
        }

        EtapaKanban atual = EtapaKanban.peloNome(orcamento.getEtapa());
        EtapaKanban proxima = atual.proxima();

        if (proxima == null) {
            throw new IllegalStateException("O card já está na última etapa (" + atual.getNome() + ").");
        }

        List<String> pendencias = pendencias(orcamento, atual);
        if (!pendencias.isEmpty()) {
            throw new IllegalArgumentException(
                    "Preencha antes de avançar para " + proxima.getNome() + ": " + String.join(", ", pendencias) + ".");
        }

        LocalDateTime agora = LocalDateTime.now();
        orcamento.setEtapa(proxima.getNome());
        orcamento.setEtapaAtualizadaEm(agora);

        MudancaEtapa mudanca = new MudancaEtapa();
        mudanca.setOrcamento(orcamento);
        mudanca.setEtapaAnterior(atual.getNome());
        mudanca.setEtapaNova(proxima.getNome());
        mudanca.setResponsavelId(responsavel.getId());
        mudanca.setResponsavelNome(responsavel.getNome());
        mudanca.setDataHora(agora);
        mudancaRepository.save(mudanca);

        OrcamentoComercial salvo = orcamentoRepository.save(orcamento);

        historicoService.registrar(TipoEntidade.ETAPA_KANBAN, salvo.getId(),
                HistoricoService.identificar(salvo.getId(), salvo.getClienteNome()),
                AcaoHistorico.MUDANCA_ETAPA,
                HistoricoService.mudanca("Etapa", atual.getNome(), proxima.getNome()));

        return cartao(salvo);
    }

    private CartaoKanban cartao(OrcamentoComercial orcamento) {
        EtapaKanban etapa = EtapaKanban.peloNome(orcamento.getEtapa());
        EtapaKanban proxima = etapa.proxima();

        if (orcamento.getDesfecho() == DesfechoOrcamento.PERDIDO) {
            return new CartaoKanban(orcamento, List.of(), null);
        }

        return new CartaoKanban(orcamento, pendencias(orcamento, etapa), proxima == null ? null : proxima.getNome());
    }

    // O que ainda falta na etapa atual para o card poder avançar (RF11).
    private List<String> pendencias(OrcamentoComercial orcamento, EtapaKanban etapa) {
        List<String> faltando = new ArrayList<>();

        switch (etapa) {
            case ORCAMENTO -> {
                if (orcamento.getDesfecho() != DesfechoOrcamento.GANHO) faltando.add("Desfecho Ganho");
                if (orcamento.getClienteId() == null) faltando.add("Cliente cadastrado");
                if (vazio(orcamento.getLevantamentoTecnico())) faltando.add("Levantamento técnico");
                if (orcamento.getMateriaisPrevistos().isEmpty()) faltando.add("Materiais previstos");
                if (orcamento.getPrazoEstimadoDias() == null) faltando.add("Prazo estimado");
                if (orcamento.getPrecoEstimado() == null) faltando.add("Preço estimado");
            }
            case VENDA -> {
                if (vazio(orcamento.getNumeroContrato())) faltando.add("Número do contrato");
                if (orcamento.getValorVenda() == null) faltando.add("Valor da venda");
                if (orcamento.getDataEntregaAcordada() == null) faltando.add("Data de entrega acordada");
            }
            case PROJETO -> {
                if (orcamento.getProjetoOs() == null) faltando.add("Projeto/OS vinculado");
            }
            case PRODUCAO -> {
                if (orcamento.getProjetoOs() == null
                        || prazoRepository.findByProjetoOsIdOrderBySetorAsc(orcamento.getProjetoOs().getId()).isEmpty()) {
                    faltando.add("Prazos internos dos setores");
                }
            }
            case ENTREGA -> {
                if (orcamento.getDataEntregaEfetiva() == null) faltando.add("Data da entrega ao cliente");
            }
            case GARANTIA -> {
                // Última etapa: não há para onde avançar.
            }
        }

        return faltando;
    }

    private OrcamentoComercial buscarOrcamento(Long id) {
        return orcamentoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Card " + id + " não encontrado no Kanban."));
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
