package br.com.saumec.materialcatalogo;

import br.com.saumec.estoque.MovimentacaoEstoqueRepository;
import br.com.saumec.historico.AcaoHistorico;
import br.com.saumec.historico.HistoricoService;
import br.com.saumec.historico.TipoEntidade;
import br.com.saumec.solicitacao.SolicitacaoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaterialCatalogoService {

    private final MaterialCatalogoRepository repository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final HistoricoService historicoService;

    public MaterialCatalogoService(
            MaterialCatalogoRepository repository,
            MovimentacaoEstoqueRepository movimentacaoRepository,
            SolicitacaoRepository solicitacaoRepository,
            HistoricoService historicoService
    ) {
        this.repository = repository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.historicoService = historicoService;
    }

    public List<MaterialCatalogo> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public MaterialCatalogo cadastrar(MaterialCatalogo material) {
        material.setId(null);
        validar(material, null);

        MaterialCatalogo salvo = repository.save(material);

        historicoService.registrar(TipoEntidade.MATERIAL, salvo.getId(),
                HistoricoService.identificar(salvo.getId(), salvo.getNome()),
                AcaoHistorico.CRIACAO, "Material cadastrado no catálogo");

        return salvo;
    }

    @Transactional
    public MaterialCatalogo atualizar(Long id, MaterialCatalogo dados) {
        MaterialCatalogo material = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Material " + id + " não encontrado."));

        // Guarda os valores antes da edição para descrever o que mudou.
        List<String> mudancas = new ArrayList<>();
        comparar(mudancas, "Nome", material.getNome(), dados.getNome());
        comparar(mudancas, "Descrição", material.getDescricao(), dados.getDescricao());
        comparar(mudancas, "Unidade", material.getUnidadeMedida(), dados.getUnidadeMedida());
        comparar(mudancas, "Categoria", material.getCategoria(), dados.getCategoria());
        comparar(mudancas, "Situação", material.isAtivo(), dados.isAtivo());
        comparar(mudancas, "Observação", material.getObservacao(), dados.getObservacao());

        material.setNome(dados.getNome());
        material.setDescricao(dados.getDescricao());
        material.setUnidadeMedida(dados.getUnidadeMedida());
        material.setCategoria(dados.getCategoria());
        material.setAtivo(dados.isAtivo());
        material.setObservacao(dados.getObservacao());

        validar(material, id);

        MaterialCatalogo salvo = repository.save(material);

        if (!mudancas.isEmpty()) {
            historicoService.registrar(TipoEntidade.MATERIAL, salvo.getId(),
                    HistoricoService.identificar(salvo.getId(), salvo.getNome()),
                    AcaoHistorico.EDICAO, String.join("; ", mudancas));
        }

        return salvo;
    }

    @Transactional
    public void excluir(Long id) {
        MaterialCatalogo material = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Material " + id + " não encontrado."));
        String nome = material.getNome();

        // Material com historico nao pode sumir: o saldo e as solicitacoes dependem dele.
        if (movimentacaoRepository.existsByMaterialId(id) || solicitacaoRepository.existsByMaterialCatalogoId(id)) {
            throw new IllegalStateException(
                    "Este material já tem movimentação de estoque ou solicitação. Para tirá-lo de uso, marque-o como inativo.");
        }

        repository.deleteById(id);

        historicoService.registrar(TipoEntidade.MATERIAL, id,
                HistoricoService.identificar(id, nome),
                AcaoHistorico.EXCLUSAO, "Material excluído do catálogo");
    }

    private void comparar(List<String> mudancas, String campo, Object antes, Object depois) {
        String valorAntes = antes == null ? "" : antes.toString().trim();
        String valorDepois = depois == null ? "" : depois.toString().trim();

        if (!Objects.equals(valorAntes, valorDepois)) {
            mudancas.add(HistoricoService.mudanca(campo, antes, depois));
        }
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
