package com.senai.ecommercepedidosbreak.dto;

import jakarta.validation.constraints.NotNull;

/** Entrada do PATCH /produtos/{id}: inativar (soft delete) ou reativar o produto. */
public record ProdutoSituacaoRequest(
        @NotNull(message = "Informe se o produto fica ativo (true) ou inativo (false)")
        Boolean ativo) {
}
