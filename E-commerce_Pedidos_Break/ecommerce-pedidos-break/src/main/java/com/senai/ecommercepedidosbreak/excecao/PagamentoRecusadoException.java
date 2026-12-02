package com.senai.ecommercepedidosbreak.excecao;

import java.math.BigDecimal;

public class PagamentoRecusadoException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String formaPagamento;
    private final BigDecimal valor;
    private final String motivo;

    public PagamentoRecusadoException(String formaPagamento, BigDecimal valor, String motivo) {
        super(String.format(Mensagens.PAGAMENTO_RECUSADO, valor, formaPagamento, motivo));
        this.formaPagamento = formaPagamento;
        this.valor = valor;
        this.motivo = motivo;
    }

    public PagamentoRecusadoException(String formaPagamento, BigDecimal valor, String motivo, Throwable causa) {
        super(String.format(Mensagens.PAGAMENTO_RECUSADO, valor, formaPagamento, motivo), causa);
        this.formaPagamento = formaPagamento;
        this.valor = valor;
        this.motivo = motivo;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getMotivo() {
        return motivo;
    }
}
