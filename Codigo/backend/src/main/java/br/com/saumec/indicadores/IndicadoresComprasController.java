package br.com.saumec.indicadores;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/indicadores-compras")
public class IndicadoresComprasController {

    private final IndicadoresComprasService service;

    public IndicadoresComprasController(IndicadoresComprasService service) {
        this.service = service;
    }

    // Exemplo: /api/indicadores-compras?dataInicial=2026-10-01&dataFinal=2026-11-11&projetoOsId=1
    @GetMapping
    public IndicadoresComprasService.Indicadores consultar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicial,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFinal,
            @RequestParam(required = false) Long projetoOsId) {

        return service.calcular(dataInicial, dataFinal, projetoOsId);
    }
}
