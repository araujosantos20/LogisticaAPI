package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
