package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.Cliente;
import br.com.logistica.logisticaapi.dto.ClienteRequest;
import br.com.logistica.logisticaapi.dto.ClienteResponse;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.repository.ClienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public Page<ClienteResponse> listarClientes(Pageable pageable) {
        Page<Cliente> clientes = repository.findAll(pageable);

        return clientes.map(cliente -> new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getDocumento(),
                cliente.getEmail(),
                cliente.getEndereco(),
                cliente.isAtivo()
        ));
    }

    public ClienteResponse buscarPorId(long id) {
        Cliente cliente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado!"));

        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getDocumento(),
                cliente.getEmail(),
                cliente.getEndereco(),
                cliente.isAtivo()
        );
    }

    public ClienteResponse buscarPorNome(String nome) {
        Cliente clienteEncontrado = repository.findByNome(nome)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado!"));

        return new ClienteResponse(
                clienteEncontrado.getId(),
                clienteEncontrado.getNome(),
                clienteEncontrado.getDocumento(),
                clienteEncontrado.getEmail(),
                clienteEncontrado.getEndereco(),
                clienteEncontrado.isAtivo()
        );
    }

    public ClienteResponse salvarCliente(ClienteRequest dto) {
        return ClienteResponse.fromEntity(repository.save(dto.toEntity()));
    }

    public ClienteResponse atualizarCliente(long id, ClienteRequest dto) {
        Cliente clienteEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado para atualização!"));

        clienteEncontrado.setNome(dto.nome());
        clienteEncontrado.setDocumento(dto.documento());
        clienteEncontrado.setEmail(dto.email());
        clienteEncontrado.setEndereco(dto.endereco());

        return ClienteResponse.fromEntity(repository.save(clienteEncontrado));
    }

    public void deletarCliente(long id) {
        Cliente clienteEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado para exclusão!"));

        clienteEncontrado.setAtivo(false);

        repository.save(clienteEncontrado);
    }
}
