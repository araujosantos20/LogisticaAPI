package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Cliente;

public record ClienteResponse(
        long id,
        String nome,
        String documento,
        String email,
        String endereco,
        boolean ativo
) {

    public static ClienteResponse fromEntity(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getDocumento(),
                cliente.getEmail(),
                cliente.getEndereco(),
                cliente.isAtivo()
        );
    }
}
