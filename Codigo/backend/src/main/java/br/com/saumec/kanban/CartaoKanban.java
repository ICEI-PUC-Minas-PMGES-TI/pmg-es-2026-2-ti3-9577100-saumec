package br.com.saumec.kanban;

import br.com.saumec.orcamento.OrcamentoComercial;
import java.util.List;

/**
 * Card do Kanban: o orçamento, o que falta preencher na etapa atual
 * e para qual etapa ele segue (null na última).
 */
public record CartaoKanban(OrcamentoComercial orcamento, List<String> pendencias, String proximaEtapa) {
}
