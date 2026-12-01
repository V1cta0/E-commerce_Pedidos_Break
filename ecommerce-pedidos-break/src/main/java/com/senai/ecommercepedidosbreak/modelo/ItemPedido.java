package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "item_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Lado "muitos" guarda a chave estrangeira. LAZY: o pedido só é carregado se alguém pedir. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    /** LAZY (o padrão do @ManyToOne é EAGER): evita carregar o produto de todos os itens sem necessidade. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(name = "quantidade", nullable = false)
    private int quantidade;

    @Column(name = "preco_praticado", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoPraticado;

    /** Exigido pelo JPA. Ninguém deve usá-lo para criar itens de verdade. */
    protected ItemPedido() {
    }

    public ItemPedido(Produto produto, int quantidade) {
        this.produto = Validador.obrigatorio(produto, "produto");
        setQuantidade(quantidade);
        this.precoPraticado = produto.getPreco();
    }

    /** Chamado pelo {@link Pedido} ao adicionar o item: mantém os dois lados da relação coerentes. */
    void vincularAo(Pedido pedido) {
        this.pedido = pedido;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = Validador.inteiroPositivo(quantidade, "quantidade");
    }

    public Long getId() {
        return id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoPraticado() {
        return precoPraticado;
    }

    public BigDecimal calcularSubtotal() {
        return precoPraticado.multiply(BigDecimal.valueOf(quantidade));
    }

    @Override
    public String toString() {
        return String.format("%-20s x%-3d R$ %-10s = R$ %s",
                produto.getNome(), quantidade, precoPraticado, calcularSubtotal());
    }
}
