package br.com.logistica.logisticaapi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ItemPedidoRequest(
        @NotNull Long produtoId,
        @NotNull @PositiveOrZero int quantidade
) {
}
