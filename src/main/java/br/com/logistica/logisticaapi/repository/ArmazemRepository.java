package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Armazem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ArmazemRepository extends JpaRepository<Armazem, Long> {
    Optional<Armazem> findByNome(String nome);
}
