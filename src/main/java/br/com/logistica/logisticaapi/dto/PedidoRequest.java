package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.ItemPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequest(
        @NotNull Long clienteId,
        @NotNull Long armazemId,
        @NotEmpty @Valid List<ItemPedidoRequest> itens
) {
}
