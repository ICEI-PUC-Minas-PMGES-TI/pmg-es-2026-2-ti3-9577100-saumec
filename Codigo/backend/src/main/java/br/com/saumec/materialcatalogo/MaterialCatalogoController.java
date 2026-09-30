package br.com.saumec.materialcatalogo;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/materiais")
public class MaterialCatalogoController {

    private final MaterialCatalogoService service;

    public MaterialCatalogoController(MaterialCatalogoService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaterialCatalogo> listar() {
        return service.listar();
    }

    @PostMapping
    public MaterialCatalogo cadastrar(@RequestBody MaterialCatalogo material) {
        return service.cadastrar(material);
    }

    @PutMapping("/{id}")
    public MaterialCatalogo atualizar(
            @PathVariable Long id,
            @RequestBody MaterialCatalogo material
    ) {
        return service.atualizar(id, material);
    }

    @DeleteMapping("/{id}")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }

}
