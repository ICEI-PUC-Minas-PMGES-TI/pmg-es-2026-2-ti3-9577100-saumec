package br.com.saumec.cliente;

import br.com.saumec.orcamento.OrcamentoComercialRepository;
import br.com.saumec.projeto.ProjetoOsRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final ClienteRepository repository;
    private final OrcamentoComercialRepository orcamentoRepository;
    private final ProjetoOsRepository projetoRepository;

    public ClienteService(
            ClienteRepository repository,
            OrcamentoComercialRepository orcamentoRepository,
            ProjetoOsRepository projetoRepository
    ) {
        this.repository = repository;
        this.orcamentoRepository = orcamentoRepository;
        this.projetoRepository = projetoRepository;
    }

    public List<Cliente> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    public Cliente buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cliente " + id + " não encontrado."));
    }

    // Usado pelo orçamento e pelo projeto: só aceita cliente cadastrado e ativo.
    public Cliente buscarAtivo(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Selecione um cliente cadastrado.");
        }

        Cliente cliente = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado. Selecione um cliente cadastrado."));

        if (!cliente.isAtivo()) {
            throw new IllegalArgumentException("O cliente " + cliente.getNome() + " está inativo.");
        }

        return cliente;
    }

    @Transactional
    public Cliente cadastrar(Cliente cliente) {
        cliente.setId(null);
        validar(cliente, null);

        return repository.save(cliente);
    }

    @Transactional
    public Cliente atualizar(Long id, Cliente dados) {
        Cliente cliente = buscar(id);

        cliente.setNome(dados.getNome());
        cliente.setCpfCnpj(dados.getCpfCnpj());
        cliente.setContato(dados.getContato());
        cliente.setTelefone(dados.getTelefone());
        cliente.setEmail(dados.getEmail());
        cliente.setCidade(dados.getCidade());
        cliente.setAtivo(dados.isAtivo());
        cliente.setObservacao(dados.getObservacao());

        validar(cliente, id);

        return repository.save(cliente);
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Cliente " + id + " não encontrado.");
        }

        if (orcamentoRepository.existsByClienteId(id) || projetoRepository.existsByClienteId(id)) {
            throw new IllegalStateException(
                    "Este cliente já tem orçamento ou projeto registrado. Para tirá-lo de uso, marque-o como inativo.");
        }

        repository.deleteById(id);
    }

    private void validar(Cliente cliente, Long idAtual) {
        if (!preenchido(cliente.getNome())) {
            throw new IllegalArgumentException("O campo nome do cliente é obrigatório.");
        }

        if (!preenchido(cliente.getCpfCnpj())) {
            throw new IllegalArgumentException("O campo CPF/CNPJ é obrigatório.");
        }

        cliente.setNome(cliente.getNome().trim());

        if (cliente.getNome().length() > 150) {
            throw new IllegalArgumentException("O nome do cliente deve ter até 150 caracteres.");
        }

        // Guarda sempre formatado, para o mesmo documento digitado com ou sem
        // máscara não ser cadastrado duas vezes.
        cliente.setCpfCnpj(formatarDocumento(cliente.getCpfCnpj()));

        if (preenchido(cliente.getEmail()) && !EMAIL.matcher(cliente.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }

        cliente.setContato(textoOpcional(cliente.getContato()));
        cliente.setTelefone(textoOpcional(cliente.getTelefone()));
        cliente.setEmail(textoOpcional(cliente.getEmail()));
        cliente.setCidade(textoOpcional(cliente.getCidade()));
        cliente.setObservacao(textoOpcional(cliente.getObservacao()));

        boolean documentoJaExiste = idAtual == null
                ? repository.existsByCpfCnpj(cliente.getCpfCnpj())
                : repository.existsByCpfCnpjAndIdNot(cliente.getCpfCnpj(), idAtual);

        if (documentoJaExiste) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF/CNPJ.");
        }
    }

    private String formatarDocumento(String documento) {
        String digitos = documento.replaceAll("\\D", "");

        if (digitos.length() == 11) {
            return String.format("%s.%s.%s-%s",
                    digitos.substring(0, 3), digitos.substring(3, 6),
                    digitos.substring(6, 9), digitos.substring(9));
        }

        if (digitos.length() == 14) {
            return String.format("%s.%s.%s/%s-%s",
                    digitos.substring(0, 2), digitos.substring(2, 5), digitos.substring(5, 8),
                    digitos.substring(8, 12), digitos.substring(12));
        }

        throw new IllegalArgumentException("Informe um CPF com 11 dígitos ou um CNPJ com 14 dígitos.");
    }

    private String textoOpcional(String texto) {
        return preenchido(texto) ? texto.trim() : null;
    }

    private boolean preenchido(String texto) {
        return texto != null && !texto.isBlank();
    }

}
