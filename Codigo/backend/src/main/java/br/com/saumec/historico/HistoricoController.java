package br.com.saumec.historico;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/historico")
public class HistoricoController {

    private final HistoricoService service;

    public HistoricoController(HistoricoService service) {
        this.service = service;
    }

    // Exemplo: /api/historico?pesquisa=cabo&tipo=SOLICITACAO&acao=EDICAO&dataInicial=2026-11-01&pagina=1&tamanho=10
    @GetMapping
    public HistoricoService.Pagina consultar(
            @RequestParam(required = false) String pesquisa,
            @RequestParam(required = false) TipoEntidade tipo,
            @RequestParam(required = false) AcaoHistorico acao,
            @RequestParam(required = false) Long responsavelId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicial,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFinal,
            @RequestParam(defaultValue = "1") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {

        return service.consultar(pesquisa, tipo, acao, responsavelId, dataInicial, dataFinal, pagina, tamanho);
    }
}
