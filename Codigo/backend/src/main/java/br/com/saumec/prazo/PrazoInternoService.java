package br.com.saumec.prazo;

import br.com.saumec.projeto.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrazoInternoService {
    public record DadosPrazo(String setor, LocalDate prazo) {}
    private final PrazoInternoRepository repository;
    private final ProjetoOsRepository projetos;
    public PrazoInternoService(PrazoInternoRepository repository, ProjetoOsRepository projetos) {
        this.repository = repository;
        this.projetos = projetos;
    }
    public List<PrazoInterno> listar(Long projetoId) {
        buscarProjeto(projetoId);
        return repository.findByProjetoOsIdOrderBySetorAsc(projetoId);
    }
    private ProjetoOs buscarProjeto(Long id) {
        return projetos.findById(id).orElseThrow(() -> new NoSuchElementException("Projeto/OS não encontrado."));
    }
    @Transactional
    public List<PrazoInterno> salvar(Long projetoId, List<DadosPrazo> dados) {
        ProjetoOs projeto = buscarProjeto(projetoId);
        if (!projeto.isAtivo()) throw new IllegalArgumentException("O Projeto/OS está inativo.");
        if (dados == null || dados.isEmpty()) throw new IllegalArgumentException("Informe pelo menos um setor e seu prazo.");
        Set<String> setores = new HashSet<>();
        List<PrazoInterno> anteriores = repository.findByProjetoOsIdOrderBySetorAsc(projetoId);
        List<PrazoInterno> novos = new ArrayList<>();
        for (DadosPrazo dado : dados) {
            if (dado == null || dado.setor() == null || dado.setor().isBlank() || dado.setor().trim().length() > 100)
                throw new IllegalArgumentException("Informe um setor com até 100 caracteres em cada linha.");
            String setor = dado.setor().trim();
            if (!setores.add(setor.toLowerCase(Locale.ROOT)))
                throw new IllegalArgumentException("Cada setor deve ter apenas um prazo por Projeto/OS.");
            PrazoInterno prazo = anteriores.stream().filter(p -> p.getSetor().equalsIgnoreCase(setor))
                    .findFirst().orElseGet(PrazoInterno::new);
            if (dado.prazo() == null) throw new IllegalArgumentException("Informe o prazo de cada setor.");
            // Permite manter um prazo vencido para consulta; datas novas devem ser hoje ou futuras.
            if (dado.prazo().isBefore(LocalDate.now()) && !dado.prazo().equals(prazo.getPrazo()))
                throw new IllegalArgumentException("Um novo prazo não pode estar no passado.");
            novos.add(prazo);
        }
        // Só altera entidades depois de validar o conjunto inteiro.
        for (int i = 0; i < dados.size(); i++) {
            novos.get(i).setProjetoOs(projeto);
            novos.get(i).setSetor(dados.get(i).setor().trim());
            novos.get(i).setPrazo(dados.get(i).prazo());
        }
        repository.deleteAll(anteriores.stream().filter(p -> !novos.contains(p)).toList());
        repository.saveAll(novos);
        return repository.findByProjetoOsIdOrderBySetorAsc(projetoId);
    }
}
