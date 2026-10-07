package br.com.saumec.solicitacao;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Os status que uma solicitacao pode ter e as mudancas permitidas.
 *
 * No banco continua gravado o texto (ex.: "Compra realizada"), entao os dados
 * antigos seguem valendo. Toda mudanca de status passa por aqui.
 *
 * Mudancas automaticas (feitas pelas telas):
 *   Pendente / Em analise / Cotado -> Cotado          (registrar cotacao)
 *   Cotado / Aguardando aprovacao  -> Aprovado        (aprovar cotacao)
 *   Aprovado                       -> Compra realizada (registrar compra)
 *   Compra realizada               -> Entregue        (confirmar recebimento)
 *
 * Mudancas manuais (PUT /api/solicitacoes/{id}/status) estao em MANUAIS.
 */
public enum StatusSolicitacao {

    PENDENTE("Pendente"),
    EM_ANALISE("Em análise"),
    COTADO("Cotado"),
    AGUARDANDO_APROVACAO("Aguardando aprovação"),
    APROVADO("Aprovado"),
    COMPRA_REALIZADA("Compra realizada"),
    RECEBIDO("Recebido"),
    ENTREGUE("Entregue"),
    FINALIZADO("Finalizado"),
    CANCELADO("Cancelado");

    private static final Map<StatusSolicitacao, Set<StatusSolicitacao>> MANUAIS = Map.of(
            PENDENTE, EnumSet.of(EM_ANALISE, CANCELADO),
            EM_ANALISE, EnumSet.of(PENDENTE, CANCELADO),
            COTADO, EnumSet.of(AGUARDANDO_APROVACAO, CANCELADO),
            AGUARDANDO_APROVACAO, EnumSet.of(COTADO, CANCELADO),
            APROVADO, EnumSet.of(CANCELADO),
            RECEBIDO, EnumSet.of(FINALIZADO),
            ENTREGUE, EnumSet.of(FINALIZADO)
    );

    private static final Set<StatusSolicitacao> COTAVEIS =
            EnumSet.of(PENDENTE, EM_ANALISE, COTADO, AGUARDANDO_APROVACAO);

    private static final Set<StatusSolicitacao> APROVAVEIS =
            EnumSet.of(COTADO, AGUARDANDO_APROVACAO);

    private final String texto;

    StatusSolicitacao(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    public static StatusSolicitacao deTexto(String texto) {
        for (StatusSolicitacao status : values()) {
            if (status.texto.equalsIgnoreCase(texto == null ? "" : texto.trim())) {
                return status;
            }
        }

        throw new IllegalArgumentException("Status desconhecido: " + texto + ".");
    }

    public boolean aceitaCotacao() {
        return COTAVEIS.contains(this);
    }

    public boolean aceitaAprovacao() {
        return APROVAVEIS.contains(this);
    }

    public boolean podeMudarManualmentePara(StatusSolicitacao novo) {
        return MANUAIS.getOrDefault(this, Set.of()).contains(novo);
    }

}
