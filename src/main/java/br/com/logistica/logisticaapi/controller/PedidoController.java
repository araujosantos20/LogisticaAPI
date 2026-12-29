package br.com.logistica.logisticaapi.controller;

import br.com.logistica.logisticaapi.domain.StatusPedido;
import br.com.logistica.logisticaapi.dto.*;
import br.com.logistica.logisticaapi.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criarPedido(@Valid @RequestBody PedidoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarPedido(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<PedidoResponse>> listarPedidos(@RequestParam(required = false) Long clienteId,
                                                              @RequestParam(required = false) StatusPedido status,
                                                              @PageableDefault(sort = "criadoEm", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.listarPedidos(clienteId, status, pageable));
    }

    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<PedidoResponse> confirmar(@PathVariable long id) {
        return ResponseEntity.ok(service.confirmar(id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelar(@PathVariable long id, @Valid @RequestBody CancelamentoRequest dto) {
        return ResponseEntity.ok(service.cancelar(id, dto));
    }

    @PatchMapping("/{id}/separar")
    public ResponseEntity<PedidoResponse> separar(@PathVariable long id) {
        return ResponseEntity.ok(service.separar(id));
    }

    @PatchMapping("/{id}/despachar")
    public ResponseEntity<PedidoResponse> despachar(@PathVariable long id, @Valid @RequestBody DespachoRequest dto) {
        return ResponseEntity.ok(service.despachar(id, dto));
    }

    @PatchMapping("/{id}/entregar")
    public ResponseEntity<PedidoResponse> entregar(@PathVariable long id) {
        return ResponseEntity.ok(service.entregar(id));
    }

    @GetMapping("/{id}/entrega")
    public ResponseEntity<EntregaResponse> buscarEntregaDoPedido(@PathVariable long id) {
        return ResponseEntity.ok(service.buscarEntregaDoPedido(id));
    }
}
