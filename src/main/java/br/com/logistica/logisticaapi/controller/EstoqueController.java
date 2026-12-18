package br.com.logistica.logisticaapi.controller;

import br.com.logistica.logisticaapi.domain.Estoque;
import br.com.logistica.logisticaapi.dto.EstoqueResponse;
import br.com.logistica.logisticaapi.dto.MovimentacaoRequest;
import br.com.logistica.logisticaapi.dto.MovimentacaoResponse;
import br.com.logistica.logisticaapi.repository.EstoqueRepository;
import br.com.logistica.logisticaapi.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponse> registrar(@Valid @RequestBody MovimentacaoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto));
    }

    @GetMapping("/movimentacoes")
    public ResponseEntity<Page<MovimentacaoResponse>> listarRegistros(Pageable pageable) {
        return ResponseEntity.ok(service.listarRegistros(pageable));
    }

    @GetMapping
    public ResponseEntity<Page<EstoqueResponse>> listarSaldos(Pageable pageable) {
        return ResponseEntity.ok(service.listarSaldos(pageable));
    }

    @GetMapping("/abaixo-do-minimo")
    public ResponseEntity<Page<EstoqueResponse>> listarAbaixoMinimo(Pageable pageable) {
        return ResponseEntity.ok(service.listarAbaixoMinimo(pageable));
    }

    @PatchMapping("/{id}/minimo")
    public ResponseEntity<Estoque> definirQuantidadeMinima(@PathVariable long produtoId, @PathVariable long armazemId, @Valid @RequestBody int quantidade) {
        return ResponseEntity.ok(service.definirQuantidadeMinima(produtoId, armazemId, quantidade));
    }
}
