package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(String pedido, String forma, BigDecimal valor,
                                LocalDateTime pagoEm, String situacaoDoPedido) {

    public static PagamentoResponse de(Pedido p) {
        return new PagamentoResponse(p.getNumero(), p.getNomeDaFormaDePagamento(),
                p.calcularValorTotal(), p.getDataDoPagamento(), p.getSituacao().name());
    }
}
