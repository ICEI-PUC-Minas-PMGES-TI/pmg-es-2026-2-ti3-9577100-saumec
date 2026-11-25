package br.com.saumec.apontamentohoras;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ApontamentoHorasRequest(
        Long projetoOsId,
        LocalDate data,
        BigDecimal horas,
        String atividade) {}
