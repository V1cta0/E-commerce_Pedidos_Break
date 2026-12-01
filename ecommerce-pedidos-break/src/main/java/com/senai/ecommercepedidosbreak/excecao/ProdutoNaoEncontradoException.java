package com.senai.ecommercepedidosbreak.excecao;

public class ProdutoNaoEncontradoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final Long id;

    public ProdutoNaoEncontradoException(Long id) {
        super(String.format(Mensagens.PRODUTO_NAO_ENCONTRADO, id));
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
