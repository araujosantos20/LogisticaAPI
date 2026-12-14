package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Cliente;
import br.com.logistica.logisticaapi.domain.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByNome(String nome);
    Page<Cliente> findByAtivoTrue(Pageable pageable);
    boolean existsByDocumento(String documento);
    boolean existsByDocumentoAndIdNot(String documento, long id);
}
