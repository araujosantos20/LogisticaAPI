package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {
}
