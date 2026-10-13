// package br.com.saumec.grupo;

// import java.util.List;

// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// @RestController
// @RequestMapping("/api/grupos")
// public class GrupoController {

//     private final GrupoService service;

//     public GrupoController(GrupoService service) {
//         this.service = service;
//     }

//     @PostMapping
//     public Grupo criar(@RequestBody Grupo grupo) {
//         return service.criar(grupo);
//     }

//     @GetMapping
//     public List<Grupo> listarTodos() {
//         return service.listarTodos();
//     }
// }


package br.com.saumec.grupo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grupos")
public class GrupoController {

    private final GrupoService service;

    public GrupoController(GrupoService service) {
        this.service = service;
    }

    @PostMapping
    public Grupo criar(@RequestBody Grupo grupo) {
        return service.criar(grupo);
    }

    @GetMapping
    public List<Grupo> listarTodos() {
        return service.listarTodos();
    }

    @PutMapping("/{id}")
    public Grupo atualizar(
        @PathVariable Long id,
        @RequestBody Grupo grupo
    ) {
        return service.atualizar(id, grupo);
    }
}