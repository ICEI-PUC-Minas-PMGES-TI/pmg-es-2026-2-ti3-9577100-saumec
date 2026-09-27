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
        return repository.save(grupo);
    }

    public List<Grupo> listarTodos() {
        return repository.findAll();
    }
}