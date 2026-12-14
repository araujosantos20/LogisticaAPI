package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.domain.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ArmazemRepository extends JpaRepository<Armazem, Long> {
    Optional<Armazem> findByNome(String nome);
    boolean existsByNome(String nome);
    Page<Armazem> findByAtivoTrue(Pageable pageable);
    boolean existsByNomeAndIdNot(String nome, long id);
}
