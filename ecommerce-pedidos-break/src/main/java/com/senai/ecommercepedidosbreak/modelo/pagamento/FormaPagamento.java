package com.senai.ecommercepedidosbreak.modelo.pagamento;

import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public abstract class FormaPagamento {

    private BigDecimal valor;
    private LocalDateTime dataDoPagamento;

    protected FormaPagamento(BigDecimal valor) {
        setValor(valor);
    }

    public void setValor(BigDecimal valor) {
        this.valor = Validador.positivo(valor, "valor do pagamento");
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDateTime getDataDoPagamento() {
        return dataDoPagamento;
    }

    protected void marcarComoProcessado() {
        this.dataDoPagamento = LocalDateTime.now();
    }

    public String getNomeDaForma() {
        return getClass().getSimpleName();
    }

    public abstract void processar() throws PagamentoRecusadoException;

    public String getResumo() {
        return String.format("%s no valor de R$ %s", getClass().getSimpleName(), valor);
    }
}
