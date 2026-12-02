package com.senai.ecommercepedidosbreak.excecao;

public class PedidoNaoEncontradoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String numero;

    public PedidoNaoEncontradoException(String numero) {
        super(String.format(Mensagens.PEDIDO_NAO_ENCONTRADO, numero));
        this.numero = numero;
    }

    public String getNumero() {
        return numero;
    }
}
