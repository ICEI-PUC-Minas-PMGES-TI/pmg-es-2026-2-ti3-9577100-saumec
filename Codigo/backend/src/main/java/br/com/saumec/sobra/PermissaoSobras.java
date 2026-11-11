package br.com.saumec.sobra;

import br.com.saumec.grupo.GrupoRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Acrescenta a tela aos grupos existentes sem substituir suas demais permissões. */
@Component
public class PermissaoSobras {

    private final GrupoRepository grupos;

    public PermissaoSobras(GrupoRepository grupos) {
        this.grupos = grupos;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void liberarTela() {
        for (var grupo : grupos.findAll()) {
            if ("Almoxarifado".equals(grupo.getNome()) || "Administrador".equals(grupo.getNome())) {
                grupo.getPaginasPermitidas().add("sobras");
            }
        }
    }
}
