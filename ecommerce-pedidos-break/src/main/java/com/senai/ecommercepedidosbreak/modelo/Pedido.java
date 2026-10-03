package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.modelo.pagamento.FormaPagamento;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido {

    private final String numero;
    private final Cliente cliente;
    private final LocalDateTime data;
    private SituacaoPedido situacao;
    private final List<ItemPedido> itens = new ArrayList<>();
    private FormaPagamento formaPagamento;

    public Pedido(String numero, Cliente cliente) {
        this.numero = Validador.textoObrigatorio(numero, "número do pedido");
        this.cliente = Validador.obrigatorio(cliente, "cliente");
        this.data = LocalDateTime.now();
        this.situacao = SituacaoPedido.ABERTO;
    }

    public void adicionarItem(Produto produto, int quantidade) throws EstoqueInsuficienteException {
        Validador.obrigatorio(produto, "produto");
        if (situacao != SituacaoPedido.ABERTO) {
            throw new IllegalStateException(
                    String.format(Mensagens.PEDIDO_NAO_ACEITA_ITENS, numero, situacao));
        }
        ItemPedido item = new ItemPedido(produto, quantidade);
        produto.baixarEstoque(quantidade);
        itens.add(item);
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public BigDecimal calcularValorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            total = total.add(item.calcularSubtotal());
        }
        return total;
    }

    public void pagar(FormaPagamento formaPagamento) throws PagamentoRecusadoException {
        Validador.obrigatorio(formaPagamento, "forma de pagamento");
        if (situacao == SituacaoPedido.CANCELADO) {
            throw new IllegalStateException(String.format(Mensagens.PEDIDO_CANCELADO, numero));
        }
        if (situacao != SituacaoPedido.ABERTO) {
            throw new IllegalStateException(String.format(Mensagens.PEDIDO_JA_PAGO, numero, situacao));
        }
        if (itens.isEmpty()) {
            throw new IllegalStateException(String.format(Mensagens.PEDIDO_SEM_ITENS_PAGAMENTO, numero));
        }
        BigDecimal total = calcularValorTotal();
        if (formaPagamento.getValor().compareTo(total) != 0) {
            throw new IllegalArgumentException(
                    String.format(Mensagens.VALOR_PAGAMENTO_DIVERGENTE, formaPagamento.getValor(), total));
        }
        formaPagamento.processar();
        this.formaPagamento = formaPagamento;
        this.situacao = SituacaoPedido.PAGO;
    }

    public void finalizar() {
        if (itens.isEmpty()) {
            throw new IllegalStateException(String.format(Mensagens.PEDIDO_SEM_ITENS_FINALIZAR, numero));
        }
        if (situacao != SituacaoPedido.PAGO) {
            throw new IllegalStateException(String.format(Mensagens.PEDIDO_NAO_PAGO, numero, situacao));
        }
        this.situacao = SituacaoPedido.ENVIADO;
    }

    public String getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getData() {
        return data;
    }

    public SituacaoPedido getSituacao() {
        return situacao;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    @Override
    public String toString() {
        return "Pedido{" + numero + ", cliente=" + cliente.getNome()
                + ", situacao=" + situacao + ", itens=" + itens.size()
                + ", total=R$ " + calcularValorTotal() + "}";
    }
}
