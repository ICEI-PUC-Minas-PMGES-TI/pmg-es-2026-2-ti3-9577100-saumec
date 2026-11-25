package br.com.saumec.listamateriais;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.saumec.materialcatalogo.MaterialCatalogo;
import br.com.saumec.materialcatalogo.MaterialCatalogoRepository;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ItemListaMateriaisTest {

    @Autowired ItemListaMateriaisService service;
    @Autowired ProjetoOsRepository projetos;
    @Autowired MaterialCatalogoRepository materiais;

    @Test
    void adicionaListaEExcluiItemDoProjeto() {
        var projeto = projeto();
        var material = material(true);
        var item = service.adicionar(projeto.getId(), new ItemListaMateriaisRequest(material.getId(), 12, "  Etapa 1 "));

        assertThat(item.quantidadePrevista()).isEqualTo(12);
        assertThat(item.observacao()).isEqualTo("Etapa 1");
        assertThat(service.listar(projeto.getId())).singleElement()
                .satisfies(i -> assertThat(i.material()).isEqualTo(material.getNome()));

        service.excluir(projeto.getId(), item.id());
        assertThat(service.listar(projeto.getId())).isEmpty();
    }

    @Test
    void materialAparecePorUmaUnicaVezNoProjeto() {
        var projeto = projeto();
        var material = material(true);
        service.adicionar(projeto.getId(), new ItemListaMateriaisRequest(material.getId(), 1, null));
        assertThatThrownBy(() -> service.adicionar(projeto.getId(), new ItemListaMateriaisRequest(material.getId(), 2, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void recusaQuantidadeInvalidaMaterialInativoEProjetoInexistente() {
        var projeto = projeto();
        var ativo = material(true);
        assertThatThrownBy(() -> service.adicionar(projeto.getId(), new ItemListaMateriaisRequest(ativo.getId(), 0, null)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.adicionar(projeto.getId(), new ItemListaMateriaisRequest(material(false).getId(), 1, null)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.listar(999_999L)).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> service.excluir(projeto.getId(), 999_999L)).isInstanceOf(NoSuchElementException.class);
    }

    private ProjetoOs projeto() {
        var p = new ProjetoOs();
        p.setCodigo("T1-" + System.nanoTime());
        p.setNome("Projeto da lista");
        return projetos.save(p);
    }

    private MaterialCatalogo material(boolean ativo) {
        var m = new MaterialCatalogo();
        m.setNome("T1 material " + System.nanoTime());
        m.setUnidadeMedida("unidades");
        m.setCategoria("Teste");
        m.setAtivo(ativo);
        return materiais.save(m);
    }
}
