
package br.com.saumec.grupo;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class GrupoService {

    private final GrupoRepository repository;

    public GrupoService(GrupoRepository repository) {
        this.repository = repository;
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
                "Já existe um grupo com esse nome."
            );
        }

        grupo.setId(null);
        grupo.setNome(nome);

        return repository.save(grupo);
    }

    public List<Grupo> listarTodos() {
        return repository.findAll();
    }

    public Grupo atualizar(Long id, Grupo grupo) {
        Grupo grupoExistente = repository.findById(id)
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

        grupoExistente.setNome(nome);

        // Atualiza as permissões quando elas forem enviadas.
        if (grupo.getPaginasPermitidas() != null) {
            grupoExistente.setPaginasPermitidas(
                grupo.getPaginasPermitidas()
            );
        }

        return repository.save(grupoExistente);
    }
}
