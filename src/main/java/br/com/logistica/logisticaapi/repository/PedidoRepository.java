package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
