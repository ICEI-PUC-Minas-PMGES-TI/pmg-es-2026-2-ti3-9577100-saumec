package br.com.saumec.orcamento;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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

    @PostMapping
    public OrcamentoComercial cadastrar(@RequestBody OrcamentoComercialRequest dados) {
        return service.cadastrar(dados);
    }
}
