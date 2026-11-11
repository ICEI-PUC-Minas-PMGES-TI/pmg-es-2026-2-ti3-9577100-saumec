package br.com.saumec.sobra;

import br.com.saumec.estoque.EstoqueService;
import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.usuario.Usuario;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SobraService {

    private final SobraMaterialRepository repository;
    private final MaterialCatalogoRepository materialRepository;
    private final ProjetoOsRepository projetoRepository;
    private final EstoqueService estoqueService;

    public SobraService(
            SobraMaterialRepository repository,
            MaterialCatalogoRepository materialRepository,
            ProjetoOsRepository projetoRepository,
            EstoqueService estoqueService) {
        this.repository = repository;
        this.materialRepository = materialRepository;
        this.projetoRepository = projetoRepository;
        this.estoqueService = estoqueService;
    }

    public record SobraRequest(Long materialId, Long projetoOsId, Integer quantidade, String observacao) {
    }

    @Transactional(readOnly = true)
    public List<SobraMaterial> listar() {
        return repository.findAllByOrderByDataRegistroDescIdDesc();
    }

    @Transactional
    public SobraMaterial registrar(SobraRequest dados, Usuario responsavel) {
        if (dados == null || dados.materialId() == null) {
            throw new IllegalArgumentException("Selecione o material da sobra.");
        }
        if (dados.projetoOsId() == null) {
            throw new IllegalArgumentException("Selecione o Projeto/OS de origem da sobra.");
        }
        if (dados.quantidade() == null || dados.quantidade() <= 0) {
            throw new IllegalArgumentException("Informe uma quantidade maior que zero.");
        }

        MaterialCatalogo material = materialRepository.findById(dados.materialId())
                .orElseThrow(() -> new NoSuchElementException("Material " + dados.materialId() + " não encontrado."));
        if (!material.isAtivo()) {
            throw new IllegalArgumentException("Não é possível registrar sobra de um material inativo.");
        }

        ProjetoOs projeto = projetoRepository.findById(dados.projetoOsId())
                .orElseThrow(() -> new NoSuchElementException("Projeto/OS " + dados.projetoOsId() + " não encontrado."));
        if (!projeto.isAtivo()) {
            throw new IllegalArgumentException("Não é possível registrar sobra de um Projeto/OS inativo.");
        }

        SobraMaterial sobra = new SobraMaterial();
        sobra.setMaterial(material);
        sobra.setProjetoOs(projeto);
        sobra.setQuantidade(dados.quantidade());
        sobra.setObservacao(dados.observacao() == null || dados.observacao().isBlank()
                ? null : dados.observacao().trim());
        sobra.setDataRegistro(LocalDate.now());
        sobra.setDevolvida(false);
        sobra.setResponsavel(responsavel);
        return repository.save(sobra);
    }

    // A devolução lança a quantidade no estoque uma única vez.
    @Transactional
    public SobraMaterial devolver(Long id) {
        SobraMaterial sobra = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Sobra " + id + " não encontrada."));
        if (sobra.isDevolvida()) {
            throw new IllegalStateException("Esta sobra já foi devolvida ao estoque.");
        }

        estoqueService.registrarDevolucao(
                sobra.getMaterial(),
                sobra.getQuantidade(),
                "Sobra do " + sobra.getProjetoOs().getCodigo() + " devolvida ao estoque");

        sobra.setDevolvida(true);
        sobra.setDataDevolucao(LocalDate.now());
        return repository.save(sobra);
    }
}
