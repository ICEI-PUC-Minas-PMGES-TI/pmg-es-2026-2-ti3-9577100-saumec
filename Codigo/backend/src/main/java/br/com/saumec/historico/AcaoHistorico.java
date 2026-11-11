package br.com.saumec.historico;

public enum AcaoHistorico {

    CRIACAO("Criação"),
    EDICAO("Edição"),
    EXCLUSAO("Exclusão"),
    MUDANCA_ETAPA("Mudança de etapa");

    private final String texto;

    AcaoHistorico(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }
}
