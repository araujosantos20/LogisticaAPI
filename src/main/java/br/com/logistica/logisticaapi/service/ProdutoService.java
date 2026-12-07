package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.controller.ProdutoController;
import br.com.logistica.logisticaapi.domain.Produto;
import br.com.logistica.logisticaapi.dto.ProdutoResponse;
import br.com.logistica.logisticaapi.repository.ProdutoRepository;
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

    public List<Produto> listarProdutos() {
        return repository.findAll();
    }

    public Produto salvarProduto(ProdutoResponse dto) {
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
        if(!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado para exclusão");
        }

        repository.deleteById(id);
    }
}
