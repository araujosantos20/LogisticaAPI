package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Entrega;
import br.com.logistica.logisticaapi.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {
    Optional<Entrega> findByPedidoId(Long id);
}
