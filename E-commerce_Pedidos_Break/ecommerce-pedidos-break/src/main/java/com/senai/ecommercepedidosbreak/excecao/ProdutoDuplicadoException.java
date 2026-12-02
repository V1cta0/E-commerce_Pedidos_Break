package com.senai.ecommercepedidosbreak.excecao;

public class ProdutoDuplicadoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final String nome;

    public ProdutoDuplicadoException(String codigo, String nome) {
        super(String.format(Mensagens.PRODUTO_DUPLICADO, codigo, nome));
        this.codigo = codigo;
        this.nome = nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }
}
