package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Estoque;
import br.com.logistica.logisticaapi.domain.MovimentacaoEstoque;
import br.com.logistica.logisticaapi.domain.TipoMovimentacao;

import java.time.LocalDateTime;

public record MovimentacaoResponse(
        long id,
        long produtoId,
        long armazemId,
        TipoMovimentacao tipo,
        int quantidade,
        int quantidadeAnterior,
        int quantidadePosterior,
        String motivo,
        LocalDateTime criadoEm
) {

    public static MovimentacaoResponse fromEntity(MovimentacaoEstoque movimentacao) {
        return new MovimentacaoResponse(
                movimentacao.getId(),
                movimentacao.getEstoque().getProduto().getId(),
                movimentacao.getEstoque().getArmazem().getId(),
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                movimentacao.getQuantidadeAnterior(),
                movimentacao.getQuantidadePosterior(),
                movimentacao.getMotivo(),
                movimentacao.getCriandoEm()
        );
    }
}
