package com.senai.ecommercepedidosbreak.excecao;

public class ClienteNaoEncontradoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String documento;
    private final Long id;

    public ClienteNaoEncontradoException(String documento) {
        super(String.format(Mensagens.CLIENTE_NAO_ENCONTRADO, documento));
        this.documento = documento;
        this.id = null;
    }

    public ClienteNaoEncontradoException(Long id) {
        super(String.format(Mensagens.CLIENTE_NAO_ENCONTRADO_ID, id));
        this.documento = null;
        this.id = id;
    }

    public String getDocumento() {
        return documento;
    }

    public Long getId() {
        return id;
    }
}
