package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Estoque;
import br.com.logistica.logisticaapi.domain.MovimentacaoEstoque;
import br.com.logistica.logisticaapi.domain.TipoMovimentacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MovimentacaoRequest(
        @NotNull Estoque estoque,
        @NotNull TipoMovimentacao tipo,
        @NotNull @PositiveOrZero int quantidade,
        @NotNull @PositiveOrZero int quantidadeAnterior,
        @NotNull @PositiveOrZero int quantidadePosterior,
        @NotBlank @Size(max = 255) String motivo
        ) {

    public MovimentacaoEstoque toEntity() {
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setEstoque(estoque);
        movimentacao.setTipo(tipo);
        movimentacao.setQuantidade(quantidade);
        movimentacao.setQuantidadeAnterior(quantidadeAnterior);
        movimentacao.setQuantidadePosterior(quantidadePosterior);
        movimentacao.setMotivo(motivo);
        return movimentacao;
    }
}
