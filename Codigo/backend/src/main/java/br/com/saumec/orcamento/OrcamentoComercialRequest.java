package br.com.saumec.orcamento;

import java.math.BigDecimal;
import java.util.List;

public record OrcamentoComercialRequest(
        Long clienteId,
        String clienteNome,
        String clienteDocumento,
        String clienteContato,
        String levantamentoTecnico,
        List<MaterialPrevisto> materiaisPrevistos,
        Integer prazoEstimadoDias,
        BigDecimal precoEstimado
) {

    public record MaterialPrevisto(Long materialCatalogoId, Integer quantidade) {
    }
}
