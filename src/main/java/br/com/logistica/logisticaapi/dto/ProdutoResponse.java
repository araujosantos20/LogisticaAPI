package br.com.logistica.logisticaapi.dto;

import br.com.logistica.logisticaapi.domain.Produto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProdutoResponse(
        long id, String sku, String nome, String categoria,
        BigDecimal preco, boolean ativo, LocalDateTime criadoEm) {}
