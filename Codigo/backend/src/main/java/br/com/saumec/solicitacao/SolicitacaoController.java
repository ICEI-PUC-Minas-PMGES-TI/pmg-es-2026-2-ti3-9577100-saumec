package br.com.saumec.solicitacao;

import br.com.saumec.comum.VerificadorDeAcesso;
import br.com.saumec.usuario.Usuario;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// As cotacoes ficam em br.com.saumec.cotacao.CotacaoController.
@RestController
@RequestMapping("/api/solicitacoes")
public class SolicitacaoController {

    private final SolicitacaoService service;

    public SolicitacaoController(SolicitacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Solicitacao> listar(
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuarioLogado,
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

        return service.listar(
                usuarioLogado,
                pesquisa,
                status,
                prioridade,
                setorProjeto,
                dataInicial,
                dataFinal
        );
    }

    @GetMapping("/{id}")
    public Solicitacao buscarPorId(
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuarioLogado,
            @PathVariable Long id) {

        return service.buscarPorId(id, usuarioLogado);
    }

    @PostMapping
    public Solicitacao criar(
            @RequestAttribute(VerificadorDeAcesso.USUARIO_LOGADO) Usuario usuarioLogado,
            @RequestBody Solicitacao solicitacao) {

        return service.criar(usuarioLogado, solicitacao);
    }

    @PutMapping("/{id}/status")
    public Solicitacao atualizarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> corpo) {

        return service.atualizarStatus(id, corpo.get("status"));
    }

}
