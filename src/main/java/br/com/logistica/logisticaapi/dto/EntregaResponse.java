package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Entrega;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EntregaResponse(
        Long id,
        Long pedidoId,
        String transportadora,
        String codigoRastreio,
        LocalDate previsaoEntrega,
        LocalDateTime dataEntrega,
        LocalDateTime criadoEm
) {
    public static EntregaResponse fromEntity(Entrega entrega) {
        return new EntregaResponse(
                entrega.getId(),
                entrega.getPedido().getId(),
                entrega.getTransportadora(),
                entrega.getCodigoRastreio(),
                entrega.getPrevisaoEntrega(),
                entrega.getDataEntrega(),
                entrega.getCriadoEm()
        );
    }
}
