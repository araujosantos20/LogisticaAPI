package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.Produto;
import br.com.logistica.logisticaapi.dto.ProdutoRequest;
import br.com.logistica.logisticaapi.dto.ProdutoResponse;
import br.com.logistica.logisticaapi.exception.ConflitoException;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ConflitoException("Já existe um produto com este SKU!");
        }

        return repository.save(dto.toEntity());
    }

    public Produto atualizarProduto(long id, ProdutoRequest produto) {
        Produto produtoEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado para atualização"));

        produtoEncontrado.setSku(produto.sku());
        produtoEncontrado.setNome(produto.nome());
        produtoEncontrado.setCategoria(produto.categoria());
        produtoEncontrado.setPreco(produto.preco());

        return repository.save(produtoEncontrado);
    }

    public void deletarProduto(long id) {
        Produto produtoEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado para atualização"));

        produtoEncontrado.setAtivo(false);
        repository.save(produtoEncontrado);
    }
}
