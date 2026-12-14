package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    boolean existsBySku(String sku);
}
