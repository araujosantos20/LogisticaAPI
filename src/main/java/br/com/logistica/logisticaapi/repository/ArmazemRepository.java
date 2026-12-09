package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Armazem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArmazemRepository extends JpaRepository<Armazem, Long> {
    Armazem findByNome(String nome);
}
