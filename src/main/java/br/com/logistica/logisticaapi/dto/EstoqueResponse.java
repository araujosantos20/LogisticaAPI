package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Estoque;

public record EstoqueResponse(
        long id,
        long produtoId,
        String produtoSku,
        String produtoNome,
        long armazemId,
        String armazemNome,
        int quantidade,
        int quantidadeMinima,
        boolean abaixoDoMinimo
) {

    public static EstoqueResponse fromEntity(Estoque estoque) {
        return new EstoqueResponse(
                estoque.getId(),
                estoque.getProduto().getId(),
                estoque.getProduto().getSku(),
                estoque.getProduto().getNome(),
                estoque.getArmazem().getId(),
                estoque.getArmazem().getNome(),
                estoque.getQuantidade(),
                estoque.getQuantidadeMinima(),
                estoque.getQuantidade() <= estoque.getQuantidadeMinima()
        );
    }
}
