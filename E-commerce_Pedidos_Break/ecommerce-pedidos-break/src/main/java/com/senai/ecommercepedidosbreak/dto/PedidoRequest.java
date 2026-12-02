package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.servico.PedidoServico.ItemSolicitado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Entrada do POST /pedidos: quem compra (pelo documento) e o que compra. */
public record PedidoRequest(
        @NotBlank(message = "Documento do cliente é obrigatório")
        String documentoCliente,
        @NotEmpty(message = "Informe ao menos um item")
        List<@Valid ItemPedidoRequest> itens) {

    public List<ItemSolicitado> paraItensSolicitados() {
        return itens.stream().map(i -> new ItemSolicitado(i.produtoId(), i.quantidade())).toList();
    }
}
