package br.com.saumec.fornecedor;

import br.com.saumec.compra.CompraRepository;
import br.com.saumec.cotacao.PropostaFornecedorRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FornecedorService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final FornecedorRepository repository;
    private final PropostaFornecedorRepository propostaRepository;
    private final CompraRepository compraRepository;

    public FornecedorService(
            FornecedorRepository repository,
            PropostaFornecedorRepository propostaRepository,
            CompraRepository compraRepository
    ) {
        this.repository = repository;
        this.propostaRepository = propostaRepository;
        this.compraRepository = compraRepository;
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
                        "Fornecedor " + id + " não encontrado."));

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
            throw new NoSuchElementException("Fornecedor " + id + " não encontrado.");
        }

        if (propostaRepository.existsByFornecedorId(id) || compraRepository.existsByFornecedorId(id)) {
            throw new IllegalStateException(
                    "Este fornecedor já tem cotação ou compra registrada. Para tirá-lo de uso, marque-o como inativo.");
        }

        repository.deleteById(id);
    }

    private void validar(Fornecedor fornecedor, Long idAtual) {
        if (!preenchido(fornecedor.getNome())) {
            throw new IllegalArgumentException("O campo nome do fornecedor é obrigatório.");
        }

        if (!preenchido(fornecedor.getCnpj())) {
            throw new IllegalArgumentException("O campo CNPJ é obrigatório.");
        }

        // Guarda sempre no formato 00.000.000/0000-00, para o mesmo CNPJ
        // digitado com ou sem mascara nao ser cadastrado duas vezes.
        String digitos = fornecedor.getCnpj().replaceAll("\\D", "");

        if (digitos.length() != 14) {
            throw new IllegalArgumentException("Informe um CNPJ com 14 dígitos.");
        }

        fornecedor.setCnpj(String.format("%s.%s.%s/%s-%s",
                digitos.substring(0, 2), digitos.substring(2, 5), digitos.substring(5, 8),
                digitos.substring(8, 12), digitos.substring(12)));

        if (preenchido(fornecedor.getEmail()) && !EMAIL.matcher(fornecedor.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }

        if (!preenchido(fornecedor.getCategoria())) {
            throw new IllegalArgumentException("O campo categoria é obrigatório.");
        }

        boolean cnpjJaExiste = idAtual == null
                ? repository.existsByCnpjIgnoreCase(fornecedor.getCnpj())
                : repository.existsByCnpjIgnoreCaseAndIdNot(fornecedor.getCnpj(), idAtual);

        if (cnpjJaExiste) {
            throw new IllegalArgumentException("Já existe um fornecedor cadastrado com este CNPJ.");
        }
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
