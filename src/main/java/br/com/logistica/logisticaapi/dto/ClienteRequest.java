package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 11) String documento,
        @NotBlank @Email String email,
        String endereco
        ) {

    public Cliente toEntity() {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setDocumento(documento);
        c.setEmail(email);
        c.setEndereco(endereco);
        return c;
    }
}
