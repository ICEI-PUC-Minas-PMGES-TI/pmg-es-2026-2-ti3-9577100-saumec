package br.com.saumec.orcamento;

import br.com.saumec.cliente.Cliente;
import br.com.saumec.cliente.ClienteService;
import br.com.saumec.kanban.EtapaKanban;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrcamentoComercialService {

    private final OrcamentoComercialRepository orcamentoRepository;
    private final MaterialCatalogoRepository materialRepository;
    private final ClienteService clienteService;

    public OrcamentoComercialService(
            OrcamentoComercialRepository orcamentoRepository,
            MaterialCatalogoRepository materialRepository,
            ClienteService clienteService
    ) {
        this.orcamentoRepository = orcamentoRepository;
        this.materialRepository = materialRepository;
        this.clienteService = clienteService;
    }

    @Transactional(readOnly = true)
    public List<OrcamentoComercial> listar() {
        return orcamentoRepository.findAllByOrderByCriadoEmDesc();
    }

    @Transactional
    public OrcamentoComercial cadastrar(OrcamentoComercialRequest dados) {
        validar(dados);

        // Os dados do cliente vêm do cadastro (T1), não do que a tela enviou.
        Cliente cliente = clienteService.buscarAtivo(dados.clienteId());

        OrcamentoComercial orcamento = new OrcamentoComercial();
        orcamento.setClienteId(cliente.getId());
        orcamento.setClienteNome(cliente.getNome());
        orcamento.setClienteDocumento(cliente.getCpfCnpj());
        orcamento.setClienteContato(contatoDoCliente(cliente));
        orcamento.setLevantamentoTecnico(dados.levantamentoTecnico().trim());
        orcamento.setPrazoEstimadoDias(dados.prazoEstimadoDias());
        orcamento.setPrecoEstimado(dados.precoEstimado());

        for (OrcamentoComercialRequest.MaterialPrevisto material : dados.materiaisPrevistos()) {
            MaterialCatalogo catalogo = materialRepository.findById(material.materialCatalogoId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Material " + material.materialCatalogoId() + " não encontrado no catálogo."));

            if (!catalogo.isAtivo()) {
                throw new IllegalArgumentException(
                        "O material " + catalogo.getNome() + " está inativo no catálogo.");
            }

            MaterialOrcamentoPrevisto previsto = new MaterialOrcamentoPrevisto();
            previsto.setOrcamento(orcamento);
            previsto.setMaterialCatalogo(catalogo);
            previsto.setQuantidade(material.quantidade());
            orcamento.getMateriaisPrevistos().add(previsto);
        }

        return orcamentoRepository.save(orcamento);
    }

    @Transactional
    public OrcamentoComercial atualizarDesfecho(Long id, DesfechoOrcamentoRequest dados) {
        if (dados == null || dados.desfecho() == null) {
            throw new IllegalArgumentException("Selecione o desfecho do orçamento.");
        }

        String motivo = null;
        if (dados.desfecho() == DesfechoOrcamento.PERDIDO) {
            motivo = dados.motivoPerda() == null ? "" : dados.motivoPerda().strip();
            if (motivo.isBlank() || motivo.length() > 1000) {
                throw new IllegalArgumentException("Informe um motivo da perda de até 1000 caracteres.");
            }
        }

        OrcamentoComercial orcamento = orcamentoRepository.findOneById(id)
                .orElseThrow(() -> new NoSuchElementException("Orçamento " + id + " não encontrado."));
        if (EtapaKanban.peloNome(orcamento.getEtapa()) != EtapaKanban.ORCAMENTO) {
            throw new IllegalStateException("O desfecho só pode ser alterado na etapa Orçamento.");
        }

        orcamento.registrarDesfecho(dados.desfecho(), motivo);
        return orcamento;
    }

    private void validar(OrcamentoComercialRequest dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Informe os dados do orçamento.");
        }
        if (dados.clienteId() == null || dados.clienteId() <= 0) {
            throw new IllegalArgumentException("Selecione um cliente cadastrado.");
        }
        if (dados.levantamentoTecnico() == null || dados.levantamentoTecnico().isBlank()) {
            throw new IllegalArgumentException("O levantamento técnico é obrigatório.");
        }
        if (dados.levantamentoTecnico().length() > 4000) {
            throw new IllegalArgumentException("O levantamento técnico deve ter até 4000 caracteres.");
        }
        if (dados.prazoEstimadoDias() == null || dados.prazoEstimadoDias() < 1) {
            throw new IllegalArgumentException("O prazo estimado deve ser de pelo menos 1 dia.");
        }
        if (dados.precoEstimado() == null || dados.precoEstimado().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço estimado deve ser maior que zero.");
        }
        if (dados.precoEstimado().scale() > 2) {
            throw new IllegalArgumentException("O preço estimado deve ter no máximo duas casas decimais.");
        }
        if (dados.materiaisPrevistos() == null || dados.materiaisPrevistos().isEmpty()) {
            throw new IllegalArgumentException("Inclua ao menos um material previsto do catálogo.");
        }

        Set<Long> materiaisIncluidos = new HashSet<>();
        for (OrcamentoComercialRequest.MaterialPrevisto material : dados.materiaisPrevistos()) {
            if (material == null || material.materialCatalogoId() == null
                    || material.materialCatalogoId() <= 0) {
                throw new IllegalArgumentException("Selecione um material válido do catálogo.");
            }
            if (material.quantidade() == null || material.quantidade() < 1) {
                throw new IllegalArgumentException("A quantidade prevista deve ser de pelo menos 1.");
            }
            if (!materiaisIncluidos.add(material.materialCatalogoId())) {
                throw new IllegalArgumentException("Cada material pode ser incluído apenas uma vez.");
            }
        }
    }

    private String contatoDoCliente(Cliente cliente) {
        String contato = String.join(" · ", java.util.stream.Stream.of(
                        cliente.getContato(), cliente.getTelefone(), cliente.getEmail())
                .filter(texto -> texto != null && !texto.isBlank())
                .toList());
        return contato.isEmpty() ? null : contato;
    }
}
