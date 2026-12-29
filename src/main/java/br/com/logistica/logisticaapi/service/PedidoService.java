package br.com.logistica.logisticaapi.service;

import br.com.logistica.logisticaapi.domain.*;
import br.com.logistica.logisticaapi.dto.*;
import br.com.logistica.logisticaapi.exception.ConflitoException;
import br.com.logistica.logisticaapi.exception.RecursoNaoEncontradoException;
import br.com.logistica.logisticaapi.exception.RegraDeNegocioException;
import br.com.logistica.logisticaapi.repository.*;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    private final EstoqueService estoqueService;
    private final EntregaRepository entregaRepository;

    public PedidoService(ProdutoRepository produtoRepository, ArmazemRepository armazemRepository, ClienteRepository clienteRepository, PedidoRepository pedidoRepository, EstoqueService estoqueService, EntregaRepository entregaRepository) {
        this.produtoRepository = produtoRepository;
        this.armazemRepository = armazemRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.estoqueService = estoqueService;
        this.entregaRepository = entregaRepository;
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

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado!"));

        return PedidoResponse.fromEntity(pedido);
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> listarPedidos(Long clienteId, StatusPedido status, Pageable pageable) {

        if(status != null && clienteId != null) {
            Page<Pedido> pedidos = pedidoRepository.findByStatusAndClienteId(status, clienteId, pageable);
            return pedidos.map(PedidoResponse::fromEntity);
        } else if (status != null) {
            Page<Pedido> pedidos = pedidoRepository.findByStatus(status, pageable);
            return pedidos.map(PedidoResponse::fromEntity);
        } else if (clienteId != null) {
            Page<Pedido> pedidos = pedidoRepository.findByClienteId(clienteId, pageable);
            return pedidos.map(PedidoResponse::fromEntity);
        }

        Page<Pedido> pedidos = pedidoRepository.findAll(pageable);
        return pedidos.map(PedidoResponse::fromEntity);
    }

    @Transactional
    public PedidoResponse confirmar(long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado!"));

        validarStatus(pedido, StatusPedido.CRIADO);

        for(ItemPedido itens : pedido.getItens()) {
            MovimentacaoRequest dto = new MovimentacaoRequest(
                    itens.getProduto().getId(),
                    pedido.getArmazem().getId(),
                    TipoMovimentacao.SAIDA,
                    itens.getQuantidade(),
                    "Pedido: #" + pedido.getId()
            );
            estoqueService.registrar(dto);
        }

        pedido.setStatus(StatusPedido.CONFIRMADO);
        pedido.setAtualizadoEm(LocalDateTime.now());

        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse cancelar(long id, CancelamentoRequest dto) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado!"));

        // Lista com todos os status que não podem ser cancelados
        Set<StatusPedido> naoCancelaveis = Set.of(StatusPedido.EM_TRANSITO, StatusPedido.ENTREGUE, StatusPedido.CANCELADO);

        if(naoCancelaveis.contains(pedido.getStatus())) {
            throw new ConflitoException("O pedido está no status " + pedido.getStatus() + " e não pode ser cancelado!");
        }

        if (pedido.getStatus() != StatusPedido.CRIADO) {
            for (ItemPedido itens : pedido.getItens()) {
                MovimentacaoRequest mov = new MovimentacaoRequest(
                        itens.getProduto().getId(),
                        pedido.getArmazem().getId(),
                        TipoMovimentacao.ENTRADA,
                        itens.getQuantidade(),
                        "Cancelamento do Pedido #" + pedido.getId()
                );
                estoqueService.registrar(mov);
            }
        }

        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.setMotivoCancelamento(dto.motivo());
        pedido.setAtualizadoEm(LocalDateTime.now());

        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse separar(long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado!"));

        validarStatus(pedido, StatusPedido.CONFIRMADO);

        pedido.setStatus(StatusPedido.SEPARADO);
        pedido.setAtualizadoEm(LocalDateTime.now());

        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse despachar(long id, DespachoRequest dto) {

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado!"));

        validarStatus(pedido, StatusPedido.SEPARADO);

        Entrega entrega = new Entrega();
        entrega.setPedido(pedido);
        entrega.setTransportadora(dto.transportadora());
        entrega.setCodigoRastreio(dto.codigoRastreio());
        entrega.setPrevisaoEntrega(dto.previsaoEntrega());

        entregaRepository.save(entrega);

        pedido.setStatus(StatusPedido.EM_TRANSITO);
        pedido.setAtualizadoEm(LocalDateTime.now());

        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse entregar(long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado!"));

        validarStatus(pedido, StatusPedido.EM_TRANSITO);

        Entrega entrega = entregaRepository.findByPedidoId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega não encontrada!"));

        entrega.setDataEntrega(LocalDateTime.now());
        entregaRepository.save(entrega);

        pedido.setStatus(StatusPedido.ENTREGUE);
        pedido.setAtualizadoEm(LocalDateTime.now());

        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    public EntregaResponse buscarEntregaPorId(long id) {
        Entrega entrega = entregaRepository.findByPedidoId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega não encontrada!"));

        return EntregaResponse.fromEntity(entrega);
    }

    private void validarStatus(Pedido pedido, StatusPedido statusEsperado) {
        if(statusEsperado != pedido.getStatus()) {
            throw new ConflitoException("O pedido precisa estar com status "+ statusEsperado + ", mas está " + pedido.getStatus());
        }
    }
}
