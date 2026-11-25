package br.com.saumec.orcamento;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoComercialController {

    private final OrcamentoComercialService service;

    public OrcamentoComercialController(OrcamentoComercialService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrcamentoComercial> listar() {
        return service.listar();
    }

    @PutMapping("/{id}/desfecho")
    public OrcamentoComercial atualizarDesfecho(@PathVariable Long id, @RequestBody DesfechoOrcamentoRequest dados) {
        return service.atualizarDesfecho(id, dados);
    }

    @PostMapping
    public OrcamentoComercial cadastrar(@RequestBody OrcamentoComercialRequest dados) {
        return service.cadastrar(dados);
    }
}
