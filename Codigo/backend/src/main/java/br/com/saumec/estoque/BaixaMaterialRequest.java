package br.com.saumec.estoque;

public record BaixaMaterialRequest(Long materialId, Integer quantidade, Long projetoOsId) {
}
