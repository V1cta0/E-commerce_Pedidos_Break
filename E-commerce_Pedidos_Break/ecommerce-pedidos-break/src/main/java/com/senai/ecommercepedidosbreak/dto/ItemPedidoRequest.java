package com.senai.ecommercepedidosbreak.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Um item pedido: serve no POST /pedidos (dentro da lista) e no POST /pedidos/{numero}/itens. */
public record ItemPedidoRequest(
        @NotNull(message = "Produto é obrigatório")
        Long produtoId,
        @NotNull(message = "Quantidade é obrigatória")
        @Positive(message = "Quantidade deve ser maior que zero")
        Integer quantidade) {
}
