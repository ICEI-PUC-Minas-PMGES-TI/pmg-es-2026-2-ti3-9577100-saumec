package br.com.saumec.apontamentohoras;

import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.usuario.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApontamentoHorasService {
    private final ApontamentoHorasRepository repository;
    private final ProjetoOsRepository projetos;

    public ApontamentoHorasService(
            ApontamentoHorasRepository repository,
            ProjetoOsRepository projetos) {
        this.repository = repository;
        this.projetos = projetos;
    }

    @Transactional(readOnly = true)
    public List<ApontamentoHorasResponse> listarDoUsuario(Long usuarioId) {
        return repository.findAllByUsuarioIdOrderByDataDescIdDesc(usuarioId)
                .stream()
                .map(ApontamentoHorasResponse::de)
                .toList();
    }

    @Transactional
    public ApontamentoHorasResponse criar(Usuario usuario, ApontamentoHorasRequest dados) {
        if (dados == null || dados.projetoOsId() == null) {
            throw new IllegalArgumentException("Selecione um Projeto/OS.");
        }
        if (dados.data() == null) {
            throw new IllegalArgumentException("A data do apontamento é obrigatória.");
        }
        if (dados.data().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data do apontamento não pode ser futura.");
        }
        if (dados.horas() == null || dados.horas().compareTo(BigDecimal.ZERO) <= 0
                || dados.horas().compareTo(BigDecimal.valueOf(24)) > 0
                || dados.horas().scale() > 2) {
            throw new IllegalArgumentException("Informe horas entre 0,01 e 24, com até duas casas decimais.");
        }
        String atividade = dados.atividade() == null ? "" : dados.atividade().trim();
        if (atividade.isEmpty()) {
            throw new IllegalArgumentException("A atividade é obrigatória.");
        }
        if (atividade.length() > 500) {
            throw new IllegalArgumentException("A atividade deve ter até 500 caracteres.");
        }

        ProjetoOs projetoOs = projetos.findById(dados.projetoOsId())
                .orElseThrow(() -> new IllegalArgumentException("Projeto/OS não encontrado."));
        if (!projetoOs.isAtivo()) {
            throw new IllegalArgumentException("Não é possível apontar horas em um Projeto/OS inativo.");
        }

        ApontamentoHoras apontamento = new ApontamentoHoras();
        apontamento.setUsuario(usuario);
        apontamento.setProjetoOs(projetoOs);
        apontamento.setData(dados.data());
        apontamento.setHoras(dados.horas());
        apontamento.setAtividade(atividade);
        return ApontamentoHorasResponse.de(repository.save(apontamento));
    }
}
