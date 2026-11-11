package br.com.saumec.historico;

/** O que foi alterado (RF43) ou que etapa mudou (RF12). */
public enum TipoEntidade {

    MATERIAL("Material"),
    SOLICITACAO("Solicitação"),
    COMPRA("Compra"),
    ETAPA_KANBAN("Etapa do Kanban");

    private final String texto;

    TipoEntidade(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }
}
