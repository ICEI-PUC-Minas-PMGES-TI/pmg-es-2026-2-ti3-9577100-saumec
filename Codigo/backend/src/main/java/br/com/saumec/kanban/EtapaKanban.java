package br.com.saumec.kanban;

import java.util.Arrays;
import java.util.List;

/**
 * Etapas do painel Kanban (RF09), na ordem do fluxo. Cada etapa tem os campos
 * que precisam estar preenchidos antes de o card seguir para a próxima (RF11).
 */
public enum EtapaKanban {
    ORCAMENTO("Orçamento", List.of("Cliente cadastrado", "Levantamento técnico", "Materiais previstos",
            "Prazo estimado", "Preço estimado", "Desfecho Ganho")),
    VENDA("Venda", List.of("Número do contrato", "Valor da venda", "Data de entrega acordada")),
    PROJETO("Projeto", List.of("Projeto/OS vinculado")),
    PRODUCAO("Produção", List.of("Prazos internos dos setores")),
    ENTREGA("Entrega", List.of("Data da entrega ao cliente")),
    GARANTIA("Garantia", List.of());

    private final String nome;
    private final List<String> camposObrigatorios;

    EtapaKanban(String nome, List<String> camposObrigatorios) {
        this.nome = nome;
        this.camposObrigatorios = camposObrigatorios;
    }

    public String getNome() {
        return nome;
    }

    public List<String> getCamposObrigatorios() {
        return camposObrigatorios;
    }

    public EtapaKanban proxima() {
        return this == GARANTIA ? null : values()[ordinal() + 1];
    }

    // A etapa fica gravada pelo nome ("Orçamento"), como já era antes do Kanban.
    public static EtapaKanban peloNome(String nome) {
        return Arrays.stream(values())
                .filter(etapa -> etapa.nome.equalsIgnoreCase(nome))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Etapa desconhecida: " + nome));
    }
}
