package br.com.saumec.estoque;

/**
 * RF30: aviso ao comprador de que o material pedido já tem saldo em estoque.
 * É calculado na consulta; nada é gravado.
 */
public record AlertaSaldo(
        Long solicitacaoId,
        Long materialId,
        String material,
        long saldo,
        String unidade,
        int quantidadeSolicitada,
        boolean saldoSuficiente) {
}
