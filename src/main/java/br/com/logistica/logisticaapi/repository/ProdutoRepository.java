package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, long id);
    Page<Produto> findByAtivoTrue(Pageable pageable);
}
