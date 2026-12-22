package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.ItemPedido;

import java.math.BigDecimal;

public record ItemPedidoResponse(
        long produtoId,
        String produtoNome,
        String produtoSku,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
    public static ItemPedidoResponse fromEntity(ItemPedido item) {
        return new ItemPedidoResponse(
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getProduto().getSku(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()))
        );
    }
}
