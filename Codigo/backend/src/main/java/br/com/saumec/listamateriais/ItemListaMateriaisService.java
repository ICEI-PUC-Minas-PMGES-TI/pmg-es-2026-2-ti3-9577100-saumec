package br.com.saumec.listamateriais;

public record ItemListaMateriaisResponse(Long id, Long materialCatalogoId, String material, String unidadeMedida,
        Integer quantidadePrevista, String observacao) {
    static ItemListaMateriaisResponse de(ItemListaMateriais item) {
        return new ItemListaMateriaisResponse(item.getId(), item.getMaterialCatalogo().getId(),
                item.getMaterialCatalogo().getNome(), item.getMaterialCatalogo().getUnidadeMedida(),
                item.getQuantidadePrevista(), item.getObservacao());
    }
}
