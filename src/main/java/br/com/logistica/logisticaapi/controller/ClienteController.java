package br.com.logistica.logisticaapi.controller;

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
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<ClienteResponse>> listarClientes(@RequestParam(defaultValue = "false") boolean incluirInativos, Pageable pageable) {
        return ResponseEntity.ok(service.listarClientes(incluirInativos, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/nome/{nome}")
    public ResponseEntity<ClienteResponse> buscarPorNome(@PathVariable String nome) {
        return ResponseEntity.ok(service.buscarPorNome(nome));
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> salvarCliente(@Valid @RequestBody ClienteRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarCliente(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> atualizarCliente(@PathVariable long id, @Valid @RequestBody ClienteRequest dto) {
        return ResponseEntity.ok(service.atualizarCliente(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarCliente(@PathVariable long id) {
        service.deletarCliente(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<ClienteResponse> reativarCliente(@PathVariable long id) {
        return ResponseEntity.ok(service.reativarCliente(id));
    }
}
