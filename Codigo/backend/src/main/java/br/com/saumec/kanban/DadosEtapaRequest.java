package br.com.saumec.kanban;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Campos que podem ser preenchidos no card. Só os da etapa atual são gravados. */
public record DadosEtapaRequest(
        String numeroContrato,
        BigDecimal valorVenda,
        LocalDate dataEntregaAcordada,
        Long projetoOsId,
        LocalDate dataEntregaEfetiva
) {
}
