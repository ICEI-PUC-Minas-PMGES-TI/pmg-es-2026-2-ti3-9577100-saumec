package br.com.saumec.consumo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Consultas do Gestor: consumo por projeto (RF36/T3) e comparativo do projeto (RF41/T4). */
@RestController
public class ConsumoProjetoController {

    private final ConsumoProjetoService service;

    public ConsumoProjetoController(ConsumoProjetoService service) {
        this.service = service;
    }

    @GetMapping("/api/consumo-projetos/{projetoOsId}")
    public ConsumoProjetoService.ConsumoProjeto consultar(@PathVariable Long projetoOsId) {
        return service.consultar(projetoOsId);
    }

    @GetMapping("/api/comparativo-projetos")
    public ConsumoProjetoService.Comparativo comparar(@RequestParam(defaultValue = "") String busca) {
        return service.comparar(busca);
    }
}
