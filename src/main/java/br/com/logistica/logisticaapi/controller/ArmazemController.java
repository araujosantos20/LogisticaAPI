package br.com.logistica.logisticaapi.controller;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.dto.ArmazemRequest;
import br.com.logistica.logisticaapi.dto.ArmazemResponse;
import br.com.logistica.logisticaapi.service.ArmazemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/armazem")
public class ArmazemController {

    private final ArmazemService service;

    public ArmazemController(ArmazemService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<ArmazemResponse>> listarProdutos(Pageable pageable) {
        return ResponseEntity.ok(service.listarArmazem(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArmazemResponse> buscarPorId(@PathVariable long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/{nome}")
    public ResponseEntity<ArmazemResponse> buscarPorNome(@PathVariable String nome) {
        return ResponseEntity.ok(service.buscarPorNome(nome));
    }

    @PostMapping
    public ResponseEntity<Armazem> salvarArmazem(@Valid @RequestBody ArmazemRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarArmazem(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Armazem> atualizarArmazem(@PathVariable long id, @Valid @RequestBody ArmazemResponse dto) {
        return ResponseEntity.ok(service.atualizarArmazem(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarArmazem(@PathVariable long id) {
        service.deletarArmazem(id);
        return ResponseEntity.noContent().build();
    }
}
