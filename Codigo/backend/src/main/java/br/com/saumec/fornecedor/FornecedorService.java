package br.com.saumec.fornecedor;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FornecedorService {

    private final FornecedorRepository repository;

    public FornecedorService(FornecedorRepository repository) {
        this.repository = repository;
    }

    public List<Fornecedor> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public Fornecedor cadastrar(Fornecedor fornecedor) {
        fornecedor.setId(null);
        validar(fornecedor, null);

        return repository.save(fornecedor);
    }

    @Transactional
    public Fornecedor atualizar(Long id, Fornecedor dados) {
        Fornecedor fornecedor = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Fornecedor " + id + " nao encontrado."));

        fornecedor.setNome(dados.getNome());
        fornecedor.setCnpj(dados.getCnpj());
        fornecedor.setTelefone(dados.getTelefone());
        fornecedor.setEmail(dados.getEmail());
        fornecedor.setCategoria(dados.getCategoria());
        fornecedor.setAtivo(dados.isAtivo());
        fornecedor.setObservacao(dados.getObservacao());

        validar(fornecedor, id);

        return repository.save(fornecedor);
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Fornecedor " + id + " nao encontrado.");
        }

        repository.deleteById(id);
    }

    private void validar(Fornecedor fornecedor, Long idAtual) {
        if (!preenchido(fornecedor.getNome())) {
            throw new IllegalArgumentException("O campo nome do fornecedor e obrigatorio.");
        }

        if (!preenchido(fornecedor.getCnpj())) {
            throw new IllegalArgumentException("O campo CNPJ e obrigatorio.");
        }

        if (!preenchido(fornecedor.getCategoria())) {
            throw new IllegalArgumentException("O campo categoria e obrigatorio.");
        }

        boolean cnpjJaExiste = idAtual == null
                ? repository.existsByCnpjIgnoreCase(fornecedor.getCnpj())
                : repository.existsByCnpjIgnoreCaseAndIdNot(fornecedor.getCnpj(), idAtual);

        if (cnpjJaExiste) {
            throw new IllegalArgumentException("Ja existe um fornecedor cadastrado com este CNPJ.");
        }
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
