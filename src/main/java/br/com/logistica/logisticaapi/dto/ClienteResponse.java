package br.com.logistica.logisticaapi.dto;

public record ClienteResponse(
        long id,
        String nome,
        String documento,
        String email,
        String endereco,
        boolean ativo
) {
}
