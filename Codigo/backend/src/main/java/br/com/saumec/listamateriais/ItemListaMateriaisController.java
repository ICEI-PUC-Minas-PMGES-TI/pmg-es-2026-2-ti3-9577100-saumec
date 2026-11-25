package br.com.saumec.listamateriais;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projetos-os/{projetoId}/materiais")
public class ItemListaMateriaisController {
    private final ItemListaMateriaisService service;
    public ItemListaMateriaisController(ItemListaMateriaisService service) { this.service = service; }
    @GetMapping public List<ItemListaMateriaisResponse> listar(@PathVariable Long projetoId) { return service.listar(projetoId); }
    @PostMapping public ItemListaMateriaisResponse adicionar(@PathVariable Long projetoId, @RequestBody ItemListaMateriaisRequest dados) { return service.adicionar(projetoId, dados); }
    @DeleteMapping("/{itemId}") public void excluir(@PathVariable Long projetoId, @PathVariable Long itemId) { service.excluir(projetoId, itemId); }
}
