package br.com.saumec.materialcatalogo;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaterialCatalogoService {

    private final MaterialCatalogoRepository repository;

    public MaterialCatalogoService(MaterialCatalogoRepository repository) {
        this.repository = repository;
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
                        "Material " + id + " nao encontrado."));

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
            throw new NoSuchElementException("Material " + id + " nao encontrado.");
        }

        repository.deleteById(id);
    }

    private void validar(MaterialCatalogo material, Long idAtual) {
        if (!preenchido(material.getNome())) {
            throw new IllegalArgumentException("O campo nome do material e obrigatorio.");
        }

        if (!preenchido(material.getDescricao())) {
            throw new IllegalArgumentException("O campo descricao e obrigatorio.");
        }

        if (!preenchido(material.getUnidadeMedida())) {
            throw new IllegalArgumentException("O campo unidade de medida e obrigatorio.");
        }

        if (!preenchido(material.getCategoria())) {
            throw new IllegalArgumentException("O campo categoria e obrigatorio.");
        }

        boolean nomeJaExiste = idAtual == null
                ? repository.existsByNomeIgnoreCase(material.getNome())
                : repository.existsByNomeIgnoreCaseAndIdNot(material.getNome(), idAtual);

        if (nomeJaExiste) {
            throw new IllegalArgumentException("Ja existe um material cadastrado com este nome.");
        }
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
