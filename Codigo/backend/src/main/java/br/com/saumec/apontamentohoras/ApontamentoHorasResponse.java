package br.com.saumec.apontamentohoras;

import br.com.saumec.projeto.TipoProjetoOs;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ApontamentoHorasResponse(
        Long id,
        String funcionario,
        Long projetoOsId,
        String codigoProjetoOs,
        String nomeProjetoOs,
        TipoProjetoOs tipoProjetoOs,
        LocalDate data,
        BigDecimal horas,
        String atividade) {

    static ApontamentoHorasResponse de(ApontamentoHoras apontamento) {
        return new ApontamentoHorasResponse(
                apontamento.getId(),
                apontamento.getUsuario().getNome(),
                apontamento.getProjetoOs().getId(),
                apontamento.getProjetoOs().getCodigo(),
                apontamento.getProjetoOs().getNome(),
                apontamento.getProjetoOs().getTipo(),
                apontamento.getData(),
                apontamento.getHoras(),
                apontamento.getAtividade());
    }
}
