package br.com.saumec.recebimento;

import br.com.saumec.compra.Compra;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recebimentos")
public class RecebimentoController {

    private final RecebimentoService service;

    public RecebimentoController(RecebimentoService service) {
        this.service = service;
    }

    @GetMapping("/pendentes")
    public List<Compra> listarPendentes() {
        return service.listarPendentes();
    }

    @PostMapping("/{id}/confirmar")
    public Compra confirmar(
            @PathVariable Long id,
            @RequestBody RecebimentoRequest recebimento
    ) {
        return service.confirmar(id, recebimento);
    }

}
