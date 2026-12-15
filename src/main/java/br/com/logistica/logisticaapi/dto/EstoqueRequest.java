package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.domain.Estoque;
import br.com.logistica.logisticaapi.domain.Produto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record EstoqueRequest(
        @NotNull Produto produto,
        @NotNull Armazem armazem,
        @NotNull @PositiveOrZero int quantidade,
        @NotNull @PositiveOrZero int quantidadeMinima
        ) {

    public Estoque toEntity() {
        Estoque estoque = new Estoque();
        estoque.setProduto(produto);
        estoque.setArmazem(armazem);
        estoque.setQuantidade(quantidade);
        estoque.setQuantidadeMinima(quantidadeMinima);
        return estoque;
    }
}
