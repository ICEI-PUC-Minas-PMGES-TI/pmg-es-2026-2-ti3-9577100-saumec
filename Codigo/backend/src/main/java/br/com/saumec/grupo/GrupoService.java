
package br.com.saumec.grupo;

import br.com.saumec.garantia.PermissaoGarantia;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GrupoService {

    private final GrupoRepository repository;

    private static final Map<String, Set<String>> PERMISSOES_PADRAO =
        Map.of(
            "Funcionário", Set.of(
                "painel",
                "solicitacao-material",
                "catalogo-materiais",
                "apontamento-horas"
            ),
            "Comprador", Set.of(
                "painel",
                "catalogo-materiais",
                "cotacao",
                "compras",
                "fornecedores",
                "estoque"
            ),
            "Almoxarifado", Set.of(
                "painel",
                "catalogo-materiais",
                "estoque",
                "recebimento-materiais",
                "sobras"
            ),
            "Comercial", Set.of(
                PermissaoGarantia.PAGINA,
                "orcamento-comercial",
                "kanban",
                "clientes",
                "painel",
                "catalogo-materiais"
            ),
            "Projetista", Set.of(
                PermissaoGarantia.PAGINA,
                "projetos-os",
                "prazos-internos",
                "kanban",
                "painel",
                "solicitacao-material",
                "catalogo-materiais",
                "apontamento-horas"
            ),
            "Gestor", Set.of(
                PermissaoGarantia.PAGINA,
                "acompanhamento-projetos",
                "consumo-projetos",
                "comparativo-projetos",
                "indicadores-compras",
                "historico",
                "projetos-os",
                "prazos-internos",
                "kanban",
                "painel",
                "catalogo-materiais",
                "apontamento-horas"
            ),
            "Administrador", Set.of(
                PermissaoGarantia.PAGINA,
                "acompanhamento-projetos",
                "consumo-projetos",
                "comparativo-projetos",
                "indicadores-compras",
                "historico",
                "painel",
                "solicitacao-material",
                "catalogo-materiais",
                "cotacao",
                "compras",
                "fornecedores",
                "estoque",
                "recebimento-materiais",
                "sobras",
                "usuarios",
                "grupos",
                "projetos-os",
                "prazos-internos",
                "orcamento-comercial",
                "kanban",
                "clientes",
                "apontamento-horas"
            )
        );

    public GrupoService(GrupoRepository repository) {
        this.repository = repository;
    }

    private Set<String> obterPermissoesPadrao(String nome) {
        return PERMISSOES_PADRAO.entrySet()
            .stream()
            .filter(entry ->
                entry.getKey().equalsIgnoreCase(nome.trim())
            )
            .map(Map.Entry::getValue)
            .findFirst()
            .map(LinkedHashSet::new)
            .orElseGet(LinkedHashSet::new);
    }

    public Grupo criar(Grupo grupo) {
        if (grupo == null
                || grupo.getNome() == null
                || grupo.getNome().isBlank()) {
            throw new IllegalArgumentException(
                "O nome do grupo é obrigatório."
            );
        }

        String nome = grupo.getNome().trim();

        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException(
                "Já existe um grupo com o nome " + nome + "."
            );
        }

        grupo.setId(null);
        grupo.setNome(nome);

        if (grupo.getPaginasPermitidas() == null
                || grupo.getPaginasPermitidas().isEmpty()) {
            grupo.setPaginasPermitidas(
                obterPermissoesPadrao(nome)
            );
        }

        return repository.save(grupo);
    }

    public List<Grupo> listarTodos() {
        return repository.findAll();
    }

    @Transactional
    public Grupo atualizar(Long id, Grupo grupo) {
        Grupo existente = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Grupo não encontrado."
            ));

        if (grupo == null
                || grupo.getNome() == null
                || grupo.getNome().isBlank()) {
            throw new IllegalArgumentException(
                "O nome do grupo é obrigatório."
            );
        }

        String nome = grupo.getNome().trim();

        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new IllegalArgumentException(
                "Já existe outro grupo com esse nome."
            );
        }

        existente.setNome(nome);
        existente.setAtivo(grupo.getAtivo());

        if (grupo.getPaginasPermitidas() != null) {
            existente.setPaginasPermitidas(
                grupo.getPaginasPermitidas()
            );
        }

        return repository.save(existente);
    }
}
