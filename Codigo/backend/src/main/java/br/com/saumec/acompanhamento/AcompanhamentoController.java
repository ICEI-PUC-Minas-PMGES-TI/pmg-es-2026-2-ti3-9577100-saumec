package br.com.saumec.acompanhamento;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/acompanhamento-projetos")
public class AcompanhamentoController {
    private final AcompanhamentoService service;
    public AcompanhamentoController(AcompanhamentoService service) { this.service = service; }

    @GetMapping
    public AcompanhamentoService.Pagina listar(@RequestParam(defaultValue = "") String busca,
            @RequestParam(defaultValue = "") String etapa, @RequestParam(defaultValue = "") String situacao,
            @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
        return service.listar(busca, etapa, situacao, pagina, tamanho);
    }
}
