package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Armazem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArmazemRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Size(max = 200) String localizacao) {

    public Armazem toEntity() {
        Armazem armazem = new Armazem();
        armazem.setNome(nome);
        armazem.setLocalizacao(localizacao);
        return armazem;
    }
}
