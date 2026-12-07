package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.controller.ProdutoController;
import br.com.logistica.logisticaapi.domain.Produto;
import br.com.logistica.logisticaapi.dto.ProdutoRequest;
import br.com.logistica.logisticaapi.dto.ProdutoResponse;
import br.com.logistica.logisticaapi.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public Page<ProdutoResponse> listarProdutos(Pageable pageable) {
        Page<Produto> produtos = repository.findAll(pageable);

        return produtos.map(produto -> new ProdutoResponse(
                        produto.getId(),
                        produto.getSku(),
                        produto.getNome(),
                        produto.getCategoria(),
                        produto.getPreco(),
                        produto.isAtivo(),
                        produto.getCriadoEm()
                ));
    }

    public ProdutoResponse buscarProdutoPorId(long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado!"));

        return new ProdutoResponse(
                produto.getId(),
                produto.getSku(),
                produto.getNome(),
                produto.getCategoria(),
                produto.getPreco(),
                produto.isAtivo(),
                produto.getCriadoEm()
        );
    }

    public Produto salvarProduto(ProdutoRequest dto) {
        if(repository.existsBySku(dto.sku())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SKU já cadastrado!");
        }

        return repository.save(dto.toEntity());
    }

    public Produto atualizarProduto(long id, Produto produto) {
        Produto produtoEncontrado = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado para atualização"));

        produtoEncontrado.setSku(produto.getSku());
        produtoEncontrado.setNome(produto.getNome());
        produtoEncontrado.setCategoria(produto.getCategoria());
        produtoEncontrado.setPreco(produto.getPreco());

        return repository.save(produtoEncontrado);
    }

    public void deletarProduto(long id) {
        Produto produtoEncontrado = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado para atualização"));

        produtoEncontrado.setAtivo(false);
        repository.save(produtoEncontrado);
    }
}
