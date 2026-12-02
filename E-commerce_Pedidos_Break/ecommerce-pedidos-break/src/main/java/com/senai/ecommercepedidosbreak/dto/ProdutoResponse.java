package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.Produto;

import java.math.BigDecimal;

/** Saída: o que a API se compromete a devolver (versão e auditoria do banco ficam de fora). */
public record ProdutoResponse(Long id, String codigo, String nome, String descricao,
                              BigDecimal preco, int estoque, boolean ativo) {

    public static ProdutoResponse de(Produto p) {
        return new ProdutoResponse(p.getId(), p.getCodigo(), p.getNome(), p.getDescricao(),
                p.getPreco(), p.getQuantidadeEmEstoque(), p.isAtivo());
    }
}
