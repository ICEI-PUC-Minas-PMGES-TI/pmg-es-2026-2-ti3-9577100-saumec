package br.com.saumec.solicitacao;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;


@RestController
@RequestMapping("/api/solicitacoes")
public class SolicitacaoController {

    private final SolicitacaoService service;

    public SolicitacaoController(SolicitacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Solicitacao> listar(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) String pesquisa,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String prioridade,
            @RequestParam(required = false) String setorProjeto,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicial,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFinal) {

        String token = extrairToken(authorization);

        return service.listar(
                token,
                pesquisa,
                status,
                prioridade,
                setorProjeto,
                dataInicial,
                dataFinal
        );
    }

    @GetMapping("/{id}")
    public Solicitacao buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public Solicitacao criar(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Solicitacao solicitacao) {

        String token = extrairToken(authorization);

        return service.criar(token, solicitacao);
    }

    @PostMapping("/{id}/cotacoes")
    public Solicitacao cotar(@PathVariable Long id, @RequestBody Cotacao cotacao) {
        return service.cotar(id, cotacao);
    }

       @PutMapping("/{id}/status")
    public Solicitacao atualizarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> corpo) {

        return service.atualizarStatus(id, corpo.get("status"));
    }

    private String extrairToken(String authorization) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            throw new IllegalArgumentException(
                    "Token de autenticação inválido."
            );
        }

        return authorization.substring(7);
    }
}