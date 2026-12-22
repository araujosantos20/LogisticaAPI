package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.ItemPedido;
import br.com.logistica.logisticaapi.domain.Pedido;
import br.com.logistica.logisticaapi.domain.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        long id,
        long clienteId,
        String clienteNome,
        long armazemId,
        String armazemNome,
        StatusPedido status,
        BigDecimal total,
        List<ItemPedidoResponse> itens,
        LocalDateTime criadoEm
) {
    public static PedidoResponse fromEntity(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNome(),
                pedido.getArmazem().getId(),
                pedido.getArmazem().getNome(),
                pedido.getStatus(),
                pedido.getTotal(),
                pedido.getItens().stream().map(ItemPedidoResponse::fromEntity).toList(),
                pedido.getCriadoEm()
        );
    }
}
