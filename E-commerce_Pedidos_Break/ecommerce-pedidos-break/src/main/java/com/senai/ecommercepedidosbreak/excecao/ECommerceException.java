package com.senai.ecommercepedidosbreak.excecao;

public abstract class ECommerceException extends Exception {

    private static final long serialVersionUID = 1L;

    protected ECommerceException(String mensagem) {
        super(mensagem);
    }

    protected ECommerceException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
