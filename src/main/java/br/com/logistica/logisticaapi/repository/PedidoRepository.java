package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Pedido;
import br.com.logistica.logisticaapi.domain.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Page<Pedido> findByStatus(StatusPedido status, Pageable pageable);
    Page<Pedido> findByClienteId(Long clienteId, Pageable pageable);
    Page<Pedido> findByStatusAndClienteId(StatusPedido status, Long clienteId, Pageable pageable);
}
