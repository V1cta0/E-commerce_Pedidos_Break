package com.senai.ecommercepedidosbreak.excecao;

public class EstoqueInsuficienteException extends ECommerceException {

    private static final long serialVersionUID = 1L;

    private final String produto;
    private final int quantidadeSolicitada;
    private final int quantidadeDisponivel;

    public EstoqueInsuficienteException(String produto, int quantidadeSolicitada, int quantidadeDisponivel) {
        super(montarMensagem(produto, quantidadeSolicitada, quantidadeDisponivel));
        this.produto = produto;
        this.quantidadeSolicitada = quantidadeSolicitada;
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    private static String montarMensagem(String produto, int solicitada, int disponivel) {
        if (disponivel <= 0) {
            return String.format(Mensagens.PRODUTO_INDISPONIVEL, produto);
        }
        return String.format(Mensagens.ESTOQUE_INSUFICIENTE, produto, solicitada, disponivel);
    }

    public String getProduto() {
        return produto;
    }

    public int getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }
}
