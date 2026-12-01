package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.modelo.pagamento.FormaPagamento;
import com.senai.ecommercepedidosbreak.util.Validador;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, length = 30, unique = true)
    private String numero;

    /**
     * Associação com o cliente, sem cascade: apagar o cliente NÃO apaga os pedidos (política RESTRICT).
     * LAZY porque o @ManyToOne é ansioso por padrão, o que costuma gerar consultas desnecessárias.
     */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime data;

    /**
     * Sempre STRING: com ORDINAL, reordenar o enum corromperia os pedidos já gravados.
     * O JdbcTypeCode fixa a coluna como VARCHAR, igual ao schema.sql (sem isso, o Hibernate 6 pode
     * esperar um tipo ENUM nativo e o ddl-auto=validate reclamar).
     */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoPedido situacao;

    /** Composição: o item não existe fora do pedido (CASCADE + orphanRemoval). */
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    /** Objeto de pagamento da sessão atual. O que fica no banco é o nome da forma e a data. */
    @Transient
    private FormaPagamento formaPagamento;

    @Column(name = "forma_pagamento", length = 30)
    private String nomeDaFormaDePagamento;

    @Column(name = "data_pagamento")
    private LocalDateTime dataDoPagamento;

    @Version
    @Column(name = "versao", nullable = false)
    private Long versao;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /** Exigido pelo JPA. Ninguém deve usá-lo para criar pedidos de verdade. */
    protected Pedido() {
    }

    public Pedido(String numero, Cliente cliente) {
        this.numero = Validador.textoObrigatorio(numero, "número do pedido");
        this.cliente = Validador.obrigatorio(cliente, "cliente");
        this.data = LocalDateTime.now();
        this.situacao = SituacaoPedido.ABERTO;
    }

    @PrePersist
    @PreUpdate
    void registrarAtualizacao() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public void adicionarItem(Produto produto, int quantidade) throws EstoqueInsuficienteException {
        Validador.obrigatorio(produto, "produto");
        if (situacao != SituacaoPedido.ABERTO) {
            throw new IllegalStateException(
                    String.format(Mensagens.PEDIDO_NAO_ACEITA_ITENS, numero, situacao));
        }
        ItemPedido item = new ItemPedido(produto, quantidade);
        produto.baixarEstoque(quantidade);
        item.vincularAo(this);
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
        this.nomeDaFormaDePagamento = formaPagamento.getNomeDaForma();
        this.dataDoPagamento = formaPagamento.getDataDoPagamento();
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

    /**
     * Pedido já pago não se exclui: cancela-se, mudando a situação (Aula 13). O estoque reservado
     * pelos itens volta para as prateleiras. Só pedidos ABERTO ou PAGO podem ser cancelados.
     */
    public void cancelar() {
        if (situacao == SituacaoPedido.CANCELADO) {
            throw new IllegalStateException(String.format(Mensagens.PEDIDO_JA_CANCELADO, numero));
        }
        if (situacao != SituacaoPedido.ABERTO && situacao != SituacaoPedido.PAGO) {
            throw new IllegalStateException(String.format(Mensagens.PEDIDO_NAO_CANCELAVEL, numero, situacao));
        }
        for (ItemPedido item : itens) {
            item.getProduto().reporEstoque(item.getQuantidade());
        }
        this.situacao = SituacaoPedido.CANCELADO;
    }

    public Long getId() {
        return id;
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

    public String getNomeDaFormaDePagamento() {
        return nomeDaFormaDePagamento;
    }

    public LocalDateTime getDataDoPagamento() {
        return dataDoPagamento;
    }

    public Long getVersao() {
        return versao;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    @Override
    public String toString() {
        return "Pedido{" + numero + ", cliente=" + cliente.getNome()
                + ", situacao=" + situacao + ", itens=" + itens.size()
                + ", total=R$ " + calcularValorTotal() + "}";
    }
}
