package br.com.saumec.estoque;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    // Exemplo: /api/estoque?busca=cabo&ordenarPor=saldo&direcao=desc&pagina=1&tamanho=10
    @GetMapping
    public PaginaEstoque consultar(
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "material") String ordenarPor,
            @RequestParam(defaultValue = "asc") String direcao,
            @RequestParam(defaultValue = "1") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {

        return service.consultar(busca, ordenarPor, direcao, pagina, tamanho);
    }

}
