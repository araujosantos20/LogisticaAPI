package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.domain.Estoque;
import br.com.logistica.logisticaapi.domain.MovimentacaoEstoque;
import br.com.logistica.logisticaapi.domain.Produto;
import br.com.logistica.logisticaapi.dto.MovimentacaoRequest;
import br.com.logistica.logisticaapi.dto.MovimentacaoResponse;
import br.com.logistica.logisticaapi.exception.EstoqueInsuficienteException;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.repository.ArmazemRepository;
import br.com.logistica.logisticaapi.repository.EstoqueRepository;
import br.com.logistica.logisticaapi.repository.MovimentacaoEstoqueRepository;
import br.com.logistica.logisticaapi.repository.ProdutoRepository;
import jakarta.transaction.Transactional;

public class EstoqueService {

    private final ProdutoRepository produtoRepository;
    private final ArmazemRepository armazemRepository;
    private final EstoqueRepository estoqueRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;

    public EstoqueService(ProdutoRepository produtoRepository, ArmazemRepository armazemRepository, EstoqueRepository estoqueRepository, MovimentacaoEstoqueRepository movimentacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.armazemRepository = armazemRepository;
        this.estoqueRepository = estoqueRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public MovimentacaoResponse registrar(MovimentacaoRequest dto) {
        Produto produto = produtoRepository.findById(dto.produtoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado!"));
        Armazem armazem = armazemRepository.findById(dto.armazemId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazém não encontrado!"));

        Estoque estoque = estoqueRepository.findByProdutoIdAndArmazemId(dto.produtoId(), dto.armazemId())
                .orElseGet(() -> {
                    Estoque novo = new Estoque();
                    novo.setProduto(produto);
                    novo.setArmazem(armazem);
                    novo.setQuantidade(0);
                    return novo;
                });

        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        int quantidadeAnterior = movimentacao.getQuantidade();

        switch(dto.tipo()) {
            case ENTRADA:
                movimentacao.setQuantidade(quantidadeAnterior + dto.quantidade());
                movimentacao.setQuantidadeAnterior(quantidadeAnterior);
                movimentacao.setQuantidadePosterior(quantidadeAnterior + dto.quantidade());
                break;
            case SAIDA:
                if(dto.quantidade() > movimentacao.getQuantidade()) {
                    throw new EstoqueInsuficienteException("Saldo insuficiente em estoque!");
                }
                movimentacao.setQuantidade(quantidadeAnterior - dto.quantidade());
                movimentacao.setQuantidadeAnterior(quantidadeAnterior);
                movimentacao.setQuantidadePosterior(quantidadeAnterior - dto.quantidade());
                break;
            case AJUSTE:
                movimentacao.setQuantidade(dto.quantidade());
                movimentacao.setQuantidadeAnterior(quantidadeAnterior);
                movimentacao.setQuantidadePosterior(dto.quantidade());
                break;
        }

        return MovimentacaoResponse.fromEntity(movimentacaoRepository.save(movimentacao));
    }
}
