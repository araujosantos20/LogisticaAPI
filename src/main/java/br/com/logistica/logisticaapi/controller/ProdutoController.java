package br.com.logistica.logisticaapi.controller;

import br.com.logistica.logisticaapi.domain.Produto;
import br.com.logistica.logisticaapi.dto.ProdutoRequest;
import br.com.logistica.logisticaapi.dto.ProdutoResponse;
import br.com.logistica.logisticaapi.service.ProdutoService;
import jakarta.validation.Valid;
import org.apache.catalina.connector.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<ProdutoResponse>> listarProdutos(Pageable pageable) {
        return ResponseEntity.ok(service.listarProdutos(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponse> buscarProdutoPorId(@PathVariable long id) {
        return ResponseEntity.ok(service.buscarProdutoPorId(id));
    }

    @PostMapping
    public ResponseEntity<Produto> salvarProduto(@Valid @RequestBody ProdutoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarProduto(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizarProduto(@PathVariable long id, @Valid @RequestBody ProdutoRequest dto) {
        return ResponseEntity.ok(service.atualizarProduto(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarProduto(@PathVariable long id) {
        service.deletarProduto(id);
        return ResponseEntity.noContent().build();
    }
}
