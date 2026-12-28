package br.com.logistica.logisticaapi.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record DespachoRequest(
        @NotNull Long pedidoId,
        @NotBlank @Size(max = 100) String transportadora,
        @Size(max = 50) String codigoRastreio,
        @NotNull @FutureOrPresent LocalDateTime previsaoEntrega
        ) {
}
