package br.com.saumec.compra;

import br.com.saumec.solicitacao.Solicitacao;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compras")
public class CompraController {

    private final CompraService service;

    public CompraController(CompraService service) {
        this.service = service;
    }

    @GetMapping("/orcamentos-aprovados")
    public List<Solicitacao> listarOrcamentosAprovados() {
        return service.listarOrcamentosAprovados();
    }

    @PostMapping
    public Compra registrar(@RequestBody Compra compra) {
        return service.registrar(compra);
    }

}
