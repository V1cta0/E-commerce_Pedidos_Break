package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;

import java.math.BigDecimal;

public class ItemPedido {

    private final Produto produto;
    private int quantidade;
    private final BigDecimal precoPraticado;

    public ItemPedido(Produto produto, int quantidade) {
        this.produto = Validador.obrigatorio(produto, "produto");
        setQuantidade(quantidade);
        this.precoPraticado = produto.getPreco();
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = Validador.inteiroPositivo(quantidade, "quantidade");
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoPraticado() {
        return precoPraticado;
    }

    public BigDecimal calcularSubtotal() {
        return precoPraticado.multiply(BigDecimal.valueOf(quantidade));
    }

    @Override
    public String toString() {
        return String.format("%-20s x%-3d R$ %-10s = R$ %s",
                produto.getNome(), quantidade, precoPraticado, calcularSubtotal());
    }
}
