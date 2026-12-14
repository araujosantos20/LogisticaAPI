package br.com.logistica.logisticaapi.controller;

import br.com.logistica.logisticaapi.domain.Cliente;
import br.com.logistica.logisticaapi.dto.ClienteRequest;
import br.com.logistica.logisticaapi.dto.ClienteResponse;
import br.com.logistica.logisticaapi.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cliente")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<ClienteResponse>> listarClientes(Pageable pageable) {
        return ResponseEntity.ok(service.listarClientes(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/{nome}")
    public ResponseEntity<ClienteResponse> buscarPorNome(@PathVariable String nome) {
        return ResponseEntity.ok(service.buscarPorNome(nome));
    }

    @PostMapping
    public ResponseEntity<Cliente> salvarCliente(@Valid @RequestBody ClienteRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarCliente(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> atualizarCliente(@PathVariable long id, @Valid @RequestBody ClienteResponse dto) {
        return ResponseEntity.ok(service.atualizarCliente(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarCliente(@PathVariable long id) {
        service.deletarCliente(id);
        return ResponseEntity.noContent().build();
    }
}
