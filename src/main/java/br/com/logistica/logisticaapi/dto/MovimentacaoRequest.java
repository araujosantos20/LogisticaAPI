package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.TipoMovimentacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MovimentacaoRequest(
        @NotNull Long produtoId,
        @NotNull Long armazemId,
        @NotNull TipoMovimentacao tipo,
        @NotNull @PositiveOrZero Integer quantidade,
        @Size(max = 255) String motivo
        ) {
}
