package br.com.saumec.solicitacao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class SolicitacaoService {

    private final SolicitacaoRepository repository;

    public SolicitacaoService(SolicitacaoRepository repository) {
        this.repository = repository;
    }

    public List<Solicitacao> listar(
            String pesquisa,
            String status,
            String prioridade,
            String setorProjeto,
            LocalDate dataInicial,
            LocalDate dataFinal) {

        List<Solicitacao> encontradas = new ArrayList<>();

        for (Solicitacao solicitacao : repository.findAll()) {

            if (!combinaComPesquisa(solicitacao, pesquisa)) {
                continue;
            }

            if (preenchido(status) && !status.equals(solicitacao.getStatus())) {
                continue;
            }

            if (preenchido(prioridade) && !prioridade.equals(solicitacao.getPrioridade())) {
                continue;
            }

            if (preenchido(setorProjeto) && !setorProjeto.equals(solicitacao.getSetorProjeto())) {
                continue;
            }

            LocalDate dataDaSolicitacao = solicitacao.getDataSolicitacao();

            if (dataInicial != null
                    && (dataDaSolicitacao == null || dataDaSolicitacao.isBefore(dataInicial))) {
                continue;
            }

            if (dataFinal != null
                    && (dataDaSolicitacao == null || dataDaSolicitacao.isAfter(dataFinal))) {
                continue;
            }

            encontradas.add(solicitacao);
        }

        // As mais novas aparecem primeiro, como no painel.
        encontradas.sort((uma, outra) -> outra.getId().compareTo(uma.getId()));

        return encontradas;
    }

    public Solicitacao buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Solicitacao " + id + " nao encontrada."));
    }


    public Solicitacao criar(Solicitacao solicitacao) {

        exigir(solicitacao.getMaterial(), "material");
        exigir(solicitacao.getCategoria(), "categoria");
        exigir(solicitacao.getSetorProjeto(), "projeto ou setor");
        exigir(solicitacao.getUnidade(), "unidade");
        exigir(solicitacao.getPrioridade(), "prioridade");
        exigir(solicitacao.getJustificativa(), "justificativa");

        if (solicitacao.getQuantidade() == null || solicitacao.getQuantidade() <= 0) {
            throw new IllegalArgumentException("Informe uma quantidade maior que zero.");
        }

        if (solicitacao.getDataNecessidade() == null) {
            throw new IllegalArgumentException("O campo data de necessidade e obrigatorio.");
        }

        solicitacao.setId(null);
        solicitacao.setStatus("Pendente");
        solicitacao.setDataSolicitacao(LocalDate.now());
        solicitacao.setCotacao(null);

        if (!preenchido(solicitacao.getDescricao())) {
            solicitacao.setDescricao(solicitacao.getJustificativa());
        }

        if (!preenchido(solicitacao.getSolicitante())) {
            solicitacao.setSolicitante("Nao informado");
        }

        return repository.save(solicitacao);
    }


    public Solicitacao cotar(Long id, Cotacao cotacao) {

        exigir(cotacao.getFornecedor(), "fornecedor");

        if (cotacao.getValor() == null || cotacao.getValor() <= 0) {
            throw new IllegalArgumentException("Informe um valor maior que zero.");
        }

        if (cotacao.getPrazoEntrega() == null || cotacao.getPrazoEntrega() < 0) {
            throw new IllegalArgumentException("Informe o prazo de entrega em dias.");
        }

        Solicitacao solicitacao = buscarPorId(id);

        solicitacao.setCotacao(cotacao);
        solicitacao.setStatus("Cotado");

        return repository.save(solicitacao);
    }


    public Solicitacao atualizarStatus(Long id, String novoStatus) {

        exigir(novoStatus, "status");

        Solicitacao solicitacao = buscarPorId(id);

        solicitacao.setStatus(novoStatus);

        return repository.save(solicitacao);
    }


    private boolean combinaComPesquisa(Solicitacao solicitacao, String pesquisa) {

        if (!preenchido(pesquisa)) {
            return true;
        }

        String texto = pesquisa.toLowerCase().trim();

        return String.valueOf(solicitacao.getId()).contains(texto)
                || textoSeguro(solicitacao.getMaterial()).contains(texto)
                || textoSeguro(solicitacao.getSolicitante()).contains(texto);
    }

    private String textoSeguro(String texto) {
        return texto == null ? "" : texto.toLowerCase();
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

    private void exigir(String valor, String nomeDoCampo) {
        if (!preenchido(valor)) {
            throw new IllegalArgumentException("O campo " + nomeDoCampo + " e obrigatorio.");
        }
    }

}
