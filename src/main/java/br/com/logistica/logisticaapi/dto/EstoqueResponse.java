package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.domain.Estoque;
import br.com.logistica.logisticaapi.domain.Produto;

public record EstoqueResponse(
        long id,
        Produto produto,
        Armazem armazem,
        int quantidade,
        int quantidadeMinima
) {

    public static EstoqueResponse fromEntity(Estoque estoque) {
        return new EstoqueResponse(
                estoque.getId(),
                estoque.getProduto(),
                estoque.getArmazem(),
                estoque.getQuantidade(),
                estoque.getQuantidadeMinima()
        );
    }
}
