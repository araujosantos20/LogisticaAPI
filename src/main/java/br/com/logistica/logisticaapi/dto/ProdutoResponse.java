package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Produto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProdutoResponse(
        Long id, String sku, String nome, String categoria,
        BigDecimal preco, boolean ativo, LocalDateTime criadoEm) {

    public Produto toEntity() {
        Produto p = new Produto();
        p.getId(id);
        p.getSku();
        p.getNome();
        p.getCategoria();
        p.getPreco();
        p.isAtivo(ativo);
        p.getCriadoEm(criadoEm);
        return p;
    }
}
