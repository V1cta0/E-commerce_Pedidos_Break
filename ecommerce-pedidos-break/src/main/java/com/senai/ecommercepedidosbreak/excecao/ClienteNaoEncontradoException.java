package com.senai.ecommercepedidosbreak.excecao;

public class ClienteNaoEncontradoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String documento;

    public ClienteNaoEncontradoException(String documento) {
        super(String.format(Mensagens.CLIENTE_NAO_ENCONTRADO, documento));
        this.documento = documento;
    }

    public String getDocumento() {
        return documento;
    }
}
