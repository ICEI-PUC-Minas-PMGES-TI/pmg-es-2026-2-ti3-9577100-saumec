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
        if (grupo == null || grupo.getNome() == null || grupo.getNome().isBlank()) {
            throw new IllegalArgumentException("O campo nome do grupo é obrigatório.");
        }

        String nome = grupo.getNome().trim();

        // As permissões são conferidas pelo nome do grupo; dois grupos com o mesmo nome confundiriam o acesso.
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe um grupo com o nome " + nome + ".");
        }

        // Sem isso, um id enviado no corpo renomearia um grupo existente em vez de criar outro.
        grupo.setId(null);
        grupo.setNome(nome);

        return repository.save(grupo);
    }

    public List<Grupo> listarTodos() {
        return repository.findAll();
    }
}
