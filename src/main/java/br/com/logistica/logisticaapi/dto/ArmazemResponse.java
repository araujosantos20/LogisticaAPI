package br.com.logistica.logisticaapi.dto;

public record ArmazemResponse(
        long id,
        String nome,
        String localizacao,
        boolean ativo
) {
}
