package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.*;
import br.com.logistica.logisticaapi.dto.EstoqueMinimoRequest;
import br.com.logistica.logisticaapi.dto.EstoqueResponse;
import br.com.logistica.logisticaapi.dto.MovimentacaoRequest;
import br.com.logistica.logisticaapi.dto.MovimentacaoResponse;
import br.com.logistica.logisticaapi.exception.ConflitoException;
import br.com.logistica.logisticaapi.exception.EstoqueInsuficienteException;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.exception.RegraDeNegocioException;
import br.com.logistica.logisticaapi.repository.ArmazemRepository;
import br.com.logistica.logisticaapi.repository.EstoqueRepository;
import br.com.logistica.logisticaapi.repository.MovimentacaoEstoqueRepository;
import br.com.logistica.logisticaapi.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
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

        if (!produto.isAtivo()) throw new ConflitoException("Produto inativo!");
        if (!armazem.isAtivo()) throw new ConflitoException("Armazém inativo!");

        if(dto.tipo() != TipoMovimentacao.AJUSTE && dto.quantidade() <= 0) {
            throw new RegraDeNegocioException("O valor digitado precisa ser maior que 0!");
        }

        if(dto.tipo() == TipoMovimentacao.AJUSTE && (dto.motivo() == null || dto.motivo().isBlank())) {
            throw new RegraDeNegocioException("O motivo é obrigatório no ajuste!");
        }

        Estoque estoque = estoqueRepository.findByProdutoIdAndArmazemId(dto.produtoId(), dto.armazemId())
                .orElseGet(() -> {
                    Estoque novo = new Estoque();
                    novo.setProduto(produto);
                    novo.setArmazem(armazem);
                    novo.setQuantidade(0);
                    return novo;
                });

        int quantidadeAnterior = estoque.getQuantidade();

        int quantidadePosterior = switch (dto.tipo()) {
            case ENTRADA -> quantidadeAnterior + dto.quantidade();
            case SAIDA -> {
                if(dto.quantidade() > quantidadeAnterior) {
                    throw new EstoqueInsuficienteException("Saldo insuficiente, verificar estoque!");
                }
                yield quantidadeAnterior - dto.quantidade();
            }
            case AJUSTE -> dto.quantidade();
        };

        estoque.setQuantidade(quantidadePosterior);
        estoque = estoqueRepository.save(estoque);

        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setEstoque(estoque);
        movimentacao.setTipo(dto.tipo());
        movimentacao.setQuantidade(dto.quantidade());
        movimentacao.setQuantidadeAnterior(quantidadeAnterior);
        movimentacao.setQuantidadePosterior(quantidadePosterior);
        movimentacao.setMotivo(dto.motivo());

        return MovimentacaoResponse.fromEntity(movimentacaoRepository.save(movimentacao));
    }

    public Page<MovimentacaoResponse> listarRegistros(Pageable pageable) {
        Page<MovimentacaoEstoque> registros = movimentacaoRepository.findAll(pageable);

        return registros.map(MovimentacaoResponse::fromEntity);
    }

    public Page<EstoqueResponse> listarSaldos(Pageable pageable) {
        Page<Estoque> saldos = estoqueRepository.findAll(pageable);

        return saldos.map(EstoqueResponse::fromEntity);
    }

    public Page<EstoqueResponse> listarAbaixoMinimo(Pageable pageable) {
        Page<Estoque> estoques = estoqueRepository.estoqueAbaixoMinimo(pageable);

        return estoques.map(EstoqueResponse::fromEntity);
    }

    public EstoqueResponse definirQuantidadeMinima(long id, EstoqueMinimoRequest dto) {
        Estoque estoqueEncontrado = estoqueRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Estoque não encontrado!"));

        estoqueEncontrado.setQuantidadeMinima(dto.quantidadeMinima());
        return EstoqueResponse.fromEntity(estoqueRepository.save(estoqueEncontrado));
    }
}
