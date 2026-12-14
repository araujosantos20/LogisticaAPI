package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.Cliente;
import br.com.logistica.logisticaapi.dto.ClienteRequest;
import br.com.logistica.logisticaapi.dto.ClienteResponse;
import br.com.logistica.logisticaapi.dto.ProdutoResponse;
import br.com.logistica.logisticaapi.exception.ConflitoException;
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

    public Page<ClienteResponse> listarClientes(boolean incluirInativos, Pageable pageable) {
        Page<Cliente> clientes = incluirInativos
                ? repository.findAll(pageable)
                : repository.findByAtivoTrue(pageable);

        return clientes.map(ClienteResponse::fromEntity);
    }

    public ClienteResponse buscarPorId(long id) {
        Cliente clienteEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado!"));

        return ClienteResponse.fromEntity(clienteEncontrado);
    }

    public ClienteResponse buscarPorNome(String nome) {
        Cliente clienteEncontrado = repository.findByNome(nome)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado!"));

        return ClienteResponse.fromEntity(clienteEncontrado);
    }

    public ClienteResponse salvarCliente(ClienteRequest dto) {
        if(repository.existsByDocumento(dto.documento())) {
            throw new ConflitoException("Já existe um cliente com este documento!");
        }

        return ClienteResponse.fromEntity(repository.save(dto.toEntity()));
    }

    public ClienteResponse atualizarCliente(long id, ClienteRequest dto) {
        Cliente clienteEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado para atualização!"));

        clienteEncontrado.setNome(dto.nome());
        clienteEncontrado.setDocumento(dto.documento());
        clienteEncontrado.setEmail(dto.email());
        clienteEncontrado.setEndereco(dto.endereco());

        if(repository.existsByDocumentoAndIdNot(clienteEncontrado.getDocumento(), clienteEncontrado.getId())) {
            throw new ConflitoException("Já existe um cliente com este documento!");
        }

        return ClienteResponse.fromEntity(repository.save(clienteEncontrado));
    }

    public void deletarCliente(long id) {
        Cliente clienteEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado para exclusão!"));

        clienteEncontrado.setAtivo(false);

        repository.save(clienteEncontrado);
    }

    public ClienteResponse reativarCliente(long id) {
        Cliente clienteEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado!"));

        clienteEncontrado.setAtivo(true);
        return ClienteResponse.fromEntity(repository.save(clienteEncontrado));
    }
}
