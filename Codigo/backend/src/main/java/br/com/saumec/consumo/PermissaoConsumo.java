package br.com.saumec.consumo;

import br.com.saumec.grupo.GrupoRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Acrescenta as telas de consumo e comparativo aos grupos existentes sem substituir as demais permissões. */
@Component
public class PermissaoConsumo {

    public static final String CONSUMO = "consumo-projetos";
    public static final String COMPARATIVO = "comparativo-projetos";

    private final GrupoRepository grupos;

    public PermissaoConsumo(GrupoRepository grupos) {
        this.grupos = grupos;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void liberarTelas() {
        for (var grupo : grupos.findAll()) {
            if ("Gestor".equals(grupo.getNome()) || "Administrador".equals(grupo.getNome())) {
                grupo.getPaginasPermitidas().add(CONSUMO);
                grupo.getPaginasPermitidas().add(COMPARATIVO);
            }
        }
    }
}
