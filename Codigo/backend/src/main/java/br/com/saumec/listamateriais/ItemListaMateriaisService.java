package br.com.saumec.listamateriais;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lista de materiais previstos de cada Projeto/OS (RF19/T1). */
@Service
public class ItemListaMateriaisService {

    private final ItemListaMateriaisRepository repository;
    private final ProjetoOsRepository projetos;
    private final MaterialCatalogoRepository materiais;

    public ItemListaMateriaisService(
            ItemListaMateriaisRepository repository,
            ProjetoOsRepository projetos,
            MaterialCatalogoRepository materiais) {
        this.repository = repository;
        this.projetos = projetos;
        this.materiais = materiais;
    }

    @Transactional(readOnly = true)
    public List<ItemListaMateriaisResponse> listar(Long projetoId) {
        buscarProjeto(projetoId);
        return repository.findByProjetoOsIdOrderByIdAsc(projetoId).stream()
                .map(ItemListaMateriaisResponse::de)
                .toList();
    }

    @Transactional
    public ItemListaMateriaisResponse adicionar(Long projetoId, ItemListaMateriaisRequest dados) {
        ProjetoOs projeto = buscarProjeto(projetoId);
        if (dados == null || dados.materialCatalogoId() == null) {
            throw new IllegalArgumentException("Selecione um material do catálogo.");
        }
        // RN02: quantidade inteira maior que zero.
        if (dados.quantidadePrevista() == null || dados.quantidadePrevista() <= 0) {
            throw new IllegalArgumentException("A quantidade prevista deve ser maior que zero.");
        }
        MaterialCatalogo material = materiais.findById(dados.materialCatalogoId())
                .orElseThrow(() -> new NoSuchElementException("Material não encontrado."));
        if (!material.isAtivo()) {
            throw new IllegalArgumentException("O material está inativo no catálogo.");
        }
        // RN01: um material aparece uma única vez na lista do Projeto/OS.
        if (repository.existsByProjetoOsIdAndMaterialCatalogoId(projetoId, material.getId())) {
            throw new IllegalArgumentException("Este material já está na lista do Projeto/OS.");
        }

        ItemListaMateriais item = new ItemListaMateriais();
        item.setProjetoOs(projeto);
        item.setMaterialCatalogo(material);
        item.setQuantidadePrevista(dados.quantidadePrevista());
        String observacao = dados.observacao() == null ? "" : dados.observacao().trim();
        item.setObservacao(observacao.isEmpty() ? null : observacao);
        return ItemListaMateriaisResponse.de(repository.save(item));
    }

    @Transactional
    public void excluir(Long projetoId, Long itemId) {
        ItemListaMateriais item = repository.findByIdAndProjetoOsId(itemId, projetoId)
                .orElseThrow(() -> new NoSuchElementException("Item da lista não encontrado."));
        repository.delete(item);
    }

    private ProjetoOs buscarProjeto(Long id) {
        return projetos.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Projeto/OS não encontrado."));
    }
}
