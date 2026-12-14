package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Armazem;

public record ArmazemResponse(
        long id,
        String nome,
        String localizacao,
        boolean ativo
) {

    public static ArmazemResponse fromEntity(Armazem armazem) {
        return new ArmazemResponse(
                armazem.getId(),
                armazem.getNome(),
                armazem.getLocalizacao(),
                armazem.isAtivo()
        );
    };
}
