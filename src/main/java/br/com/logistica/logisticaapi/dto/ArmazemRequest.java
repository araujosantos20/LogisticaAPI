package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Armazem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArmazemRequest(
        @NotBlank @Size(min = 150) String nome,

        String localizacao) {

    public Armazem toEntity() {
        Armazem armazem = new Armazem();
        armazem.setNome(nome);
        armazem.setLocalicazao(localizacao);
        return armazem;
    }
}
