package br.com.saumec.garantia;

import br.com.saumec.garantia.ChamadoGarantia.Situacao;
import br.com.saumec.projeto.ProjetoOs;
import br.com.saumec.projeto.ProjetoOsRepository;
import br.com.saumec.usuario.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ChamadoGarantiaService {

    public record ProjetoEntregue(Long id, String codigo, String nome) {}

    public record Chamado(Long id, Long projetoId, String projetoCodigo, String projetoNome,
                          String descricao, Situacao situacao, Long abertoPorId, String abertoPorNome,
                          LocalDateTime abertoEm, Long responsavelId, String responsavelNome,
                          String solucao, LocalDateTime encerradoEm) {}

    private final ChamadoGarantiaRepository chamados;
    private final ProjetoOsRepository projetos;

    public ChamadoGarantiaService(ChamadoGarantiaRepository chamados, ProjetoOsRepository projetos) {
        this.chamados = chamados;
        this.projetos = projetos;
    }

    public List<ProjetoEntregue> listarProjetosEntregues() {
        return projetos.buscarEntregues(null).stream()
                .map(projeto -> new ProjetoEntregue(projeto.getId(), projeto.getCodigo(), projeto.getNome()))
                .toList();
    }

    public List<Chamado> listar() {
        return chamados.findAllByOrderByIdDesc().stream().map(this::paraResposta).toList();
    }

    @Transactional
    public Chamado abrir(Long projetoId, String descricao, Usuario autor) {
        String obrigatorios = "Selecione o Projeto/OS e descreva o problema.";
        if (projetoId == null) {
            throw new IllegalArgumentException(obrigatorios);
        }
        String problema = textoObrigatorio(descricao, obrigatorios);
        ProjetoOs projeto = projetos.buscarEntregues(projetoId).stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Selecione um Projeto/OS já entregue."));

        return paraResposta(chamados.save(new ChamadoGarantia(projeto, problema, autor)));
    }

    @Transactional
    public Chamado assumir(Long id, Usuario usuario) {
        ChamadoGarantia chamado = buscarParaAlterar(id);
        if (chamado.getSituacao() != Situacao.ABERTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este chamado já foi assumido.");
        }
        chamado.assumir(usuario);
        return paraResposta(chamado);
    }

    @Transactional
    public Chamado encerrar(Long id, String solucao, Usuario usuario) {
        ChamadoGarantia chamado = buscarParaAlterar(id);
        if (chamado.getSituacao() != Situacao.EM_ATENDIMENTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O chamado precisa estar em atendimento.");
        }
        if (!usuario.getId().equals(chamado.getResponsavelId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente o responsável pode encerrar o chamado.");
        }
        chamado.encerrar(textoObrigatorio(solucao, "Informe a solução aplicada."));
        return paraResposta(chamado);
    }

    private ChamadoGarantia buscarParaAlterar(Long id) {
        return chamados.findChamadoById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado."));
    }

    private String textoObrigatorio(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        String texto = valor.strip();
        if (texto.length() > 2000) {
            throw new IllegalArgumentException("Use até 2000 caracteres.");
        }
        return texto;
    }

    private Chamado paraResposta(ChamadoGarantia chamado) {
        ProjetoOs projeto = chamado.getProjeto();
        return new Chamado(chamado.getId(), projeto.getId(), projeto.getCodigo(), projeto.getNome(),
                chamado.getDescricao(), chamado.getSituacao(), chamado.getAbertoPorId(),
                chamado.getAbertoPorNome(), chamado.getAbertoEm(), chamado.getResponsavelId(),
                chamado.getResponsavelNome(), chamado.getSolucao(), chamado.getEncerradoEm());
    }
}
