package br.com.saumec.estoque;

import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    private final EstoqueService service;
    private final AlertaSaldoService alertaSaldoService;

    public EstoqueController(EstoqueService service, AlertaSaldoService alertaSaldoService) {
        this.service = service;
        this.alertaSaldoService = alertaSaldoService;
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

    @GetMapping("/{materialId}/saldo")
    public long consultarSaldo(@PathVariable Long materialId) {
        return service.obterSaldo(materialId);
    }

    @PostMapping("/baixas")
    public void registrarBaixa(@RequestBody BaixaMaterialRequest dados) {
        service.registrarBaixa(dados);
    }

    // RF30 (T4): solicitações antes da compra cujo material já tem saldo.
    @GetMapping("/alertas-saldo")
    public List<AlertaSaldo> alertasDeSaldo() {
        return alertaSaldoService.listar();
    }

}
