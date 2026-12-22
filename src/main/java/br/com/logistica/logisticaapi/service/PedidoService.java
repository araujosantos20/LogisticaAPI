package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.*;
import br.com.logistica.logisticaapi.dto.ItemPedidoRequest;
import br.com.logistica.logisticaapi.dto.PedidoRequest;
import br.com.logistica.logisticaapi.dto.PedidoResponse;
import br.com.logistica.logisticaapi.exception.ConflitoException;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.exception.RegraDeNegocioException;
import br.com.logistica.logisticaapi.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
public class PedidoService {

    private final ProdutoRepository produtoRepository;
    private final ArmazemRepository armazemRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoService(ProdutoRepository produtoRepository, ArmazemRepository armazemRepository, ClienteRepository clienteRepository, PedidoRepository pedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.armazemRepository = armazemRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public PedidoResponse criarPedido(PedidoRequest dto) {
        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado!"));
        Armazem armazem = armazemRepository.findById(dto.armazemId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Armazém não encontrado!"));

        if(!cliente.isAtivo()) {
            throw new ConflitoException("Cliente inativo!");
        }
        if (!armazem.isAtivo()) {
            throw new ConflitoException("Armazem inativo!");
        }

        Pedido pedido = new Pedido();
        Set<Long> listaIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for(ItemPedidoRequest itemDto : dto.itens()) {
            if (!listaIds.add(itemDto.produtoId())) {
                throw new RegraDeNegocioException("Produto repetido no pedido!");
            }

            Produto produto = produtoRepository.findById(itemDto.produtoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado!"));

            if (!produto.isAtivo()) {
                throw new ConflitoException("Produto inativo!");
            }

            ItemPedido itemPedido = new ItemPedido();
            itemPedido.setProduto(produto);
            itemPedido.setQuantidade(itemDto.quantidade());
            itemPedido.setPrecoUnitario(produto.getPreco());
            total = total.add(itemPedido.getPrecoUnitario().multiply(BigDecimal.valueOf(itemPedido.getQuantidade())));
            pedido.adicionarItem(itemPedido);
        }

        pedido.setCliente(cliente);
        pedido.setArmazem(armazem);
        pedido.setTotal(total);
        pedido.setStatus(StatusPedido.CRIADO);
        pedido.setAtualizadoEm(LocalDateTime.now());

        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }
}
