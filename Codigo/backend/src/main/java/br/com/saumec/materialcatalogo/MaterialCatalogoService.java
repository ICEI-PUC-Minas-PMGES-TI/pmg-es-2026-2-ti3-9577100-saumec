package br.com.saumec.materialcatalogo;

import br.com.saumec.estoque.MovimentacaoEstoqueRepository;
import br.com.saumec.solicitacao.SolicitacaoRepository;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaterialCatalogoService {

    private final MaterialCatalogoRepository repository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final SolicitacaoRepository solicitacaoRepository;

    public MaterialCatalogoService(
            MaterialCatalogoRepository repository,
            MovimentacaoEstoqueRepository movimentacaoRepository,
            SolicitacaoRepository solicitacaoRepository
    ) {
        this.repository = repository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
    }

    public List<MaterialCatalogo> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public MaterialCatalogo cadastrar(MaterialCatalogo material) {
        material.setId(null);
        validar(material, null);

        return repository.save(material);
    }

    @Transactional
    public MaterialCatalogo atualizar(Long id, MaterialCatalogo dados) {
        MaterialCatalogo material = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Material " + id + " não encontrado."));

        material.setNome(dados.getNome());
        material.setDescricao(dados.getDescricao());
        material.setUnidadeMedida(dados.getUnidadeMedida());
        material.setCategoria(dados.getCategoria());
        material.setAtivo(dados.isAtivo());
        material.setObservacao(dados.getObservacao());

        validar(material, id);

        return repository.save(material);
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Material " + id + " não encontrado.");
        }

        // Material com historico nao pode sumir: o saldo e as solicitacoes dependem dele.
        if (movimentacaoRepository.existsByMaterialId(id) || solicitacaoRepository.existsByMaterialCatalogoId(id)) {
            throw new IllegalStateException(
                    "Este material já tem movimentação de estoque ou solicitação. Para tirá-lo de uso, marque-o como inativo.");
        }

        repository.deleteById(id);
    }

    private void validar(MaterialCatalogo material, Long idAtual) {
        if (!preenchido(material.getNome())) {
            throw new IllegalArgumentException("O campo nome do material é obrigatório.");
        }

        if (!preenchido(material.getDescricao())) {
            throw new IllegalArgumentException("O campo descrição é obrigatório.");
        }

        if (!preenchido(material.getUnidadeMedida())) {
            throw new IllegalArgumentException("O campo unidade de medida é obrigatório.");
        }

        if (!preenchido(material.getCategoria())) {
            throw new IllegalArgumentException("O campo categoria é obrigatório.");
        }

        boolean nomeJaExiste = idAtual == null
                ? repository.existsByNomeIgnoreCase(material.getNome())
                : repository.existsByNomeIgnoreCaseAndIdNot(material.getNome(), idAtual);

        if (nomeJaExiste) {
            throw new IllegalArgumentException("Já existe um material cadastrado com este nome.");
        }
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
