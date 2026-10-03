package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.math.BigDecimal;

public class Produto {

    private static int totalDeProdutosCriados = 0;

    private final String codigo;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private int quantidadeEmEstoque;
    private boolean ativo;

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

    @Override
    public String toString() {
        return "Produto{" + codigo + " - " + nome + ", R$ " + preco
                + ", estoque=" + quantidadeEmEstoque + ", ativo=" + ativo + "}";
    }
}
