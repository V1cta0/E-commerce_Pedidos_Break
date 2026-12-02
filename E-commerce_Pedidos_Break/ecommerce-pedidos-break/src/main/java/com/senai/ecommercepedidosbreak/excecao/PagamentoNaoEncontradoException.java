package com.senai.ecommercepedidosbreak.excecao;

/** O pedido existe, mas ainda não foi pago: não há pagamento para consultar (vira 404 na API). */
public class PagamentoNaoEncontradoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String numeroDoPedido;

    public PagamentoNaoEncontradoException(String numeroDoPedido) {
        super(String.format(Mensagens.PAGAMENTO_NAO_ENCONTRADO, numeroDoPedido));
        this.numeroDoPedido = numeroDoPedido;
    }

    public String getNumeroDoPedido() {
        return numeroDoPedido;
    }
}
