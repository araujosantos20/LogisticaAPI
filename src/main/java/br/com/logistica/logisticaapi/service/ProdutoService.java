package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.Produto;
import br.com.logistica.logisticaapi.dto.ProdutoRequest;
import br.com.logistica.logisticaapi.dto.ProdutoResponse;
import br.com.logistica.logisticaapi.exception.ConflitoException;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public Page<ProdutoResponse> listarProdutos(boolean incluirInativos, Pageable pageable) {
        Page<Produto> produtos = incluirInativos
                ? repository.findAll(pageable)
                : repository.findByAtivoTrue(pageable);

        return produtos.map(ProdutoResponse::fromEntity);
    }

    public ProdutoResponse buscarProdutoPorId(long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado!"));

        return ProdutoResponse.fromEntity(produto);
    }

    public ProdutoResponse salvarProduto(ProdutoRequest dto) {
        if(repository.existsBySku(dto.sku())) {
            throw new ConflitoException("Já existe um produto com este SKU!");
        }

        return ProdutoResponse.fromEntity(repository.save(dto.toEntity()));
    }

    public ProdutoResponse atualizarProduto(long id, ProdutoRequest produto) {
        Produto produtoEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado para atualização!"));

        produtoEncontrado.setSku(produto.sku());
        produtoEncontrado.setNome(produto.nome());
        produtoEncontrado.setCategoria(produto.categoria());
        produtoEncontrado.setPreco(produto.preco());

        if(repository.existsBySkuAndIdNot(produtoEncontrado.getSku(), produtoEncontrado.getId())) {
            throw new ConflitoException("Já existe um produto com este SKU!");
        }

        return ProdutoResponse.fromEntity(repository.save(produtoEncontrado));
    }

    public void deletarProduto(long id) {
        Produto produtoEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado para a exclusão!"));

        produtoEncontrado.setAtivo(false);
        repository.save(produtoEncontrado);
    }

    public ProdutoResponse reativarProduto(long id) {
        Produto produtoEncontrado = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado!"));

        produtoEncontrado.setAtivo(true);
        return ProdutoResponse.fromEntity(repository.save(produtoEncontrado));
    }
}
