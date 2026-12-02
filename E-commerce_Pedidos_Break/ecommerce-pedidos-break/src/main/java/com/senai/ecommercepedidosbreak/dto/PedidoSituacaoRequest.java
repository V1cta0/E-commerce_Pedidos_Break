package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import jakarta.validation.constraints.NotNull;

/** Entrada do PATCH /pedidos/{numero}: ENVIADO ou CANCELADO. */
public record PedidoSituacaoRequest(
        @NotNull(message = "Situação é obrigatória")
        SituacaoPedido situacao) {
}
