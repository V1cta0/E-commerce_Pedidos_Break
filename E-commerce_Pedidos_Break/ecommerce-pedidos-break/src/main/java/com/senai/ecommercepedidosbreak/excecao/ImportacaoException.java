package com.senai.ecommercepedidosbreak.excecao;

public class ImportacaoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String arquivo;

    public ImportacaoException(String arquivo, Throwable causa) {
        super(String.format(Mensagens.IMPORTACAO_ARQUIVO, arquivo), causa);
        this.arquivo = arquivo;
    }

    public String getArquivo() {
        return arquivo;
    }
}
