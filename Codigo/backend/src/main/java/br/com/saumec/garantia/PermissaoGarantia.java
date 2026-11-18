package br.com.saumec.garantia;

import br.com.saumec.grupo.GrupoRepository;
import java.util.Set;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PermissaoGarantia {

    public static final String PAGINA = "chamados-garantia";
    public static final Set<String> PERFIS = Set.of("Comercial", "Projetista", "Gestor", "Administrador");

    private final GrupoRepository grupos;

    public PermissaoGarantia(GrupoRepository grupos) {
        this.grupos = grupos;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void liberarTela() {
        for (var grupo : grupos.findAll()) {
            if (PERFIS.contains(grupo.getNome())) {
                grupo.getPaginasPermitidas().add(PAGINA);
            }
        }
    }
}
