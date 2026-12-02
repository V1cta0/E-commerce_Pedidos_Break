package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.ItemPedido;
import com.senai.ecommercepedidosbreak.modelo.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(String numero, ClienteResumo cliente, String situacao, LocalDateTime criadoEm,
                             List<ItemResponse> itens, BigDecimal total,
                             String formaPagamento, LocalDateTime pagoEm) {

    public record ClienteResumo(Long id, String nome) {
    }

    public record ItemResponse(Long produtoId, String produto, int quantidade,
                               BigDecimal precoPraticado, BigDecimal subtotal) {

        static ItemResponse de(ItemPedido i) {
            return new ItemResponse(i.getProduto().getId(), i.getProduto().getNome(), i.getQuantidade(),
                    i.getPrecoPraticado(), i.calcularSubtotal());
        }
    }

    public static PedidoResponse de(Pedido p) {
        return new PedidoResponse(p.getNumero(),
                new ClienteResumo(p.getCliente().getId(), p.getCliente().getNome()),
                p.getSituacao().name(), p.getData(),
                p.getItens().stream().map(ItemResponse::de).toList(),
                p.calcularValorTotal(), p.getNomeDaFormaDePagamento(), p.getDataDoPagamento());
    }
}
