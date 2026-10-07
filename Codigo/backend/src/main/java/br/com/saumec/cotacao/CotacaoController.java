package br.com.saumec.cotacao;

import br.com.saumec.solicitacao.Solicitacao;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Somente Comprador e Administrador (regra no VerificadorDeAcesso).
@RestController
@RequestMapping("/api/solicitacoes/{idSolicitacao}/cotacoes")
public class CotacaoController {

    private final CotacaoService service;

    public CotacaoController(CotacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PropostaFornecedor> listar(@PathVariable Long idSolicitacao) {
        return service.listar(idSolicitacao);
    }

    @PostMapping
    public PropostaFornecedor registrar(
            @PathVariable Long idSolicitacao,
            @RequestBody PropostaFornecedor proposta) {

        return service.registrar(idSolicitacao, proposta);
    }

    @PostMapping("/{idProposta}/aprovar")
    public Solicitacao aprovar(@PathVariable Long idSolicitacao, @PathVariable Long idProposta) {
        return service.aprovar(idSolicitacao, idProposta);
    }

}
