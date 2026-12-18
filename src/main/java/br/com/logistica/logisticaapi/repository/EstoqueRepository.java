package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Estoque;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface EstoqueRepository extends JpaRepository<Estoque, Long> {
    Optional<Estoque> findByProdutoIdAndArmazemId(long produtoId, long armazemId);

    @Query("Select e from Estoque e where e.quantidade <= e.quantidadeMinima")
    Page<Estoque> estoqueAbaixoMinimo(Pageable pageable);
}
