package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Produto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank @Size(max = 50) String sku,
        @NotBlank @Size(max = 150) String nome,
        String categoria,
        @NotNull @PositiveOrZero BigDecimal preco) {

    public Produto toEntity() {
        Produto p = new Produto();
        p.setSku(sku);
        p.setNome(nome);
        p.setCategoria(categoria);
        p.setPreco(preco);
        return p;
    }
}
