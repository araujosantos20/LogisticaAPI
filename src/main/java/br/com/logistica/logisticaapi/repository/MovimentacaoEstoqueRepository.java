package br.com.logistica.logisticaapi.repository;

import br.com.logistica.logisticaapi.domain.Armazem;
import br.com.logistica.logisticaapi.domain.Estoque;
import br.com.logistica.logisticaapi.domain.MovimentacaoEstoque;
import br.com.logistica.logisticaapi.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {
    Optional<MovimentacaoEstoque> findByEstoqueId(long estoqueId);
}
