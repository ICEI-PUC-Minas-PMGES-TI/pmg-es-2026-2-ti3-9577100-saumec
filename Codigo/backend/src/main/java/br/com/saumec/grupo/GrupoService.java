// package br.com.saumec.grupo;

// import java.util.List;

// import org.springframework.stereotype.Service;

// @Service 
// public class GrupoService {

//     private final GrupoRepository repository;

//     public GrupoService(GrupoRepository repository) {
//         this.repository = repository;
//     }

//     public Grupo criar(Grupo grupo) {
//         return repository.save(grupo);
//     }

//     public List<Grupo> listarTodos() {
//         return repository.findAll();
//     }
// }


package br.com.saumec.grupo;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GrupoService {

    private final GrupoRepository repository;

    public GrupoService(GrupoRepository repository) {
        this.repository = repository;
    }

    public List<Grupo> listarTodos() {
        return repository.findAll()
            .stream()
            .sorted((a, b) -> a.getId().compareTo(b.getId()))
            .toList();
    }

    @Transactional
    public Grupo criar(Grupo grupo) {
        validarGrupo(grupo);

        if (repository.existsByNomeIgnoreCase(grupo.getNome().trim())) {
            throw new IllegalArgumentException(
                "Já existe um grupo com esse nome."
            );
        }

        grupo.setId(null);
        grupo.setNome(grupo.getNome().trim());

        if (grupo.getAtivo() == null) {
            grupo.setAtivo(true);
        }

        return repository.save(grupo);
    }

    @Transactional
    public Grupo atualizar(Long id, Grupo dados) {
        Grupo grupo = repository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Grupo não encontrado.")
            );

        validarGrupo(dados);

        String nome = dados.getNome().trim();

        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new IllegalArgumentException(
                "Já existe outro grupo com esse nome."
            );
        }

        grupo.setNome(nome);
        grupo.setAtivo(
            dados.getAtivo() != null ? dados.getAtivo() : true
        );
        grupo.setPaginasPermitidas(dados.getPaginasPermitidas());

        return repository.save(grupo);
    }

    private void validarGrupo(Grupo grupo) {
        if (grupo.getNome() == null || grupo.getNome().isBlank()) {
            throw new IllegalArgumentException(
                "O nome do grupo é obrigatório."
            );
        }
    }
}