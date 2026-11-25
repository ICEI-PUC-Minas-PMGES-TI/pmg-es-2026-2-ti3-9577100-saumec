package br.com.saumec.listamateriais;

public record ItemListaMateriaisRequest(Long materialCatalogoId, Integer quantidadePrevista, String observacao) {}
