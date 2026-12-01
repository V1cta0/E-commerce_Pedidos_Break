package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.util.Validador;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * {@code @DynamicUpdate}: o UPDATE gerado inclui só as colunas que mudaram. É a "atualização parcial"
 * da Aula 13 - ajustar o estoque não reescreve a linha inteira.
 */
@Entity
@Table(name = "produto")
@DynamicUpdate
public class Produto {

    private static int totalDeProdutosCriados = 0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 30, unique = true)
    private String codigo;

    @Column(name = "nome", nullable = false, length = 120, unique = true)
    private String nome;

    @Column(name = "descricao", nullable = false, length = 255)
    private String descricao;

    @Column(name = "preco", nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "quantidade", nullable = false)
    private int quantidadeEmEstoque;

    /** Soft delete: produto inativo some da vitrine, mas continua nos pedidos antigos. */
    @Column(name = "ativo", nullable = false)
    private boolean ativo;

    /** Controle de concorrência otimista (coluna de versão). */
    @Version
    @Column(name = "versao", nullable = false)
    private Long versao;

    /** Auditoria: preenchida pelo sistema a cada gravação. */
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /** Exigido pelo JPA. Ninguém deve usá-lo para criar produtos de verdade. */
    protected Produto() {
    }

    public Produto(String codigo, String nome, String descricao, BigDecimal preco, int quantidadeEmEstoque) {
        this.codigo = Validador.textoObrigatorio(codigo, "código");
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
        setQuantidadeEmEstoque(quantidadeEmEstoque);
        this.ativo = true;
        totalDeProdutosCriados++;
    }

    public Produto(String codigo, String nome, BigDecimal preco, int quantidadeEmEstoque) {
        this(codigo, nome, "", preco, quantidadeEmEstoque);
    }

    @PrePersist
    @PreUpdate
    void registrarAtualizacao() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setNome(String nome) {
        this.nome = Validador.textoObrigatorio(nome, "nome");
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao == null ? "" : descricao.trim();
    }

    public void setPreco(BigDecimal preco) {
        this.preco = Validador.naoNegativo(preco, "preço");
    }

    public void setQuantidadeEmEstoque(int quantidadeEmEstoque) {
        this.quantidadeEmEstoque = Validador.inteiroNaoNegativo(quantidadeEmEstoque, "quantidade em estoque");
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getQuantidadeEmEstoque() {
        return quantidadeEmEstoque;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Long getVersao() {
        return versao;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public static int getTotalDeProdutosCriados() {
        return totalDeProdutosCriados;
    }

    public boolean temEstoqueDisponivel(int quantidade) {
        return ativo && quantidade > 0 && quantidade <= quantidadeEmEstoque;
    }

    public void baixarEstoque(int quantidade) throws EstoqueInsuficienteException {
        Validador.inteiroPositivo(quantidade, "quantidade");
        if (!ativo) {
            throw new EstoqueInsuficienteException(nome, quantidade, 0);
        }
        if (quantidade > quantidadeEmEstoque) {
            throw new EstoqueInsuficienteException(nome, quantidade, quantidadeEmEstoque);
        }
        this.quantidadeEmEstoque -= quantidade;
    }

    /** Devolve unidades ao estoque (cancelamento de pedido). */
    public void reporEstoque(int quantidade) {
        Validador.inteiroPositivo(quantidade, "quantidade");
        this.quantidadeEmEstoque += quantidade;
    }

    @Override
    public String toString() {
        return "Produto{" + codigo + " - " + nome + ", R$ " + preco
                + ", estoque=" + quantidadeEmEstoque + ", ativo=" + ativo + "}";
    }
}
