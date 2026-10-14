package br.com.saumec.projeto;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjetoOsService {
    private final ProjetoOsRepository repository;
    public ProjetoOsService(ProjetoOsRepository repository) { this.repository = repository; }
    public List<ProjetoOs> listar() { return repository.findAll(Sort.by("codigo")); }
    public ProjetoOs buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Projeto/OS não encontrado."));
    }
    @Transactional
    public ProjetoOs cadastrar(ProjetoOsRequest dados) { return salvar(new ProjetoOs(), dados); }
    @Transactional
    public ProjetoOs atualizar(Long id, ProjetoOsRequest dados) { return salvar(buscar(id), dados); }

    private ProjetoOs salvar(ProjetoOs entidade, ProjetoOsRequest dados) {
        String codigo = obrigatorio(dados.codigo(), "código", 60).toUpperCase(Locale.ROOT);
        String nome = obrigatorio(dados.nome(), "nome", 150);
        TipoProjetoOs tipo = dados.tipo() == null ? TipoProjetoOs.PROJETO : dados.tipo();
        boolean ativo = dados.ativo() == null ? entidade.isAtivo() : dados.ativo();
        repository.findByCodigoIgnoreCase(codigo).ifPresent(outro -> {
            if (!Objects.equals(outro.getId(), entidade.getId()))
                throw new IllegalStateException("Já existe um Projeto/OS com este código.");
        });
        if (entidade.getId() != null && tipo != entidade.getTipo())
            throw new IllegalArgumentException("O tipo do registro não pode ser alterado após o cadastro.");
        String descricao = opcional(dados.descricao(), "descrição", 2000);
        if (dados.dataInicio() != null && dados.prazoEntrega() != null && dados.prazoEntrega().isBefore(dados.dataInicio()))
            throw new IllegalArgumentException("O prazo de entrega não pode ser anterior à data de início.");
        ProjetoOs pai = null;
        String clienteNome;
        String clienteDocumento;
        if (tipo == TipoProjetoOs.OS) {
            if (dados.projetoPaiId() == null) throw new IllegalArgumentException("Selecione o projeto da ordem de serviço.");
            pai = repository.findById(dados.projetoPaiId())
                    .orElseThrow(() -> new IllegalArgumentException("O projeto da OS não foi encontrado."));
            if (pai.getTipo() != TipoProjetoOs.PROJETO)
                throw new IllegalArgumentException("Uma OS deve estar vinculada a um projeto, nunca a outra OS.");
            if (ativo && !pai.isAtivo()) throw new IllegalArgumentException("Selecione um projeto ativo para a OS.");
            if (entidade.getId() != null && (entidade.getProjetoPai() == null
                    || !pai.getId().equals(entidade.getProjetoPai().getId())))
                throw new IllegalArgumentException("O projeto da OS não pode ser trocado após o cadastro.");
            clienteNome = pai.getClienteNome();
            clienteDocumento = pai.getClienteDocumento();
        } else {
            if (dados.projetoPaiId() != null) throw new IllegalArgumentException("Um projeto não pode ter projeto pai.");
            clienteNome = obrigatorio(dados.clienteNome(), "cliente", 150);
            clienteDocumento = opcional(dados.clienteDocumento(), "documento do cliente", 30);
            if (!ativo && entidade.getId() != null && repository.existsByProjetoPaiIdAndAtivoTrue(entidade.getId()))
                throw new IllegalStateException("Inative as ordens de serviço vinculadas antes de inativar o projeto.");
        }
        entidade.setCodigo(codigo);
        entidade.setNome(nome);
        entidade.setTipo(tipo);
        entidade.setProjetoPai(pai);
        entidade.setClienteNome(clienteNome);
        entidade.setClienteDocumento(clienteDocumento);
        entidade.setDescricao(descricao);
        entidade.setDataInicio(dados.dataInicio());
        entidade.setPrazoEntrega(dados.prazoEntrega());
        entidade.setAtivo(ativo);
        ProjetoOs salvo = repository.save(entidade);
        if (tipo == TipoProjetoOs.PROJETO) {
            // Mantém os dados do cliente consistentes nas OS, inclusive nas já inativas.
            for (ProjetoOs os : repository.findByProjetoPaiId(salvo.getId())) {
                os.setClienteNome(clienteNome);
                os.setClienteDocumento(clienteDocumento);
            }
        }
        return salvo;
    }
    private String obrigatorio(String valor, String campo, int limite) {
        String normalizado = opcional(valor, campo, limite);
        if (normalizado.isEmpty()) throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        return normalizado;
    }
    private String opcional(String valor, String campo, int limite) {
        String texto = valor == null ? "" : valor.trim();
        if (texto.length() > limite) throw new IllegalArgumentException("O campo " + campo + " deve ter até " + limite + " caracteres.");
        return texto;
    }
}
