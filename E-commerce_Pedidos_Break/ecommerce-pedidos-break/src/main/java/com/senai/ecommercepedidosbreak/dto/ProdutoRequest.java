package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.Produto;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Entrada do POST /produtos: o que a API aceita receber. */
public record ProdutoRequest(
        @NotBlank(message = "Código é obrigatório")
        @Size(max = 30, message = "Código deve ter no máximo 30 caracteres")
        String codigo,
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres")
        String nome,
        @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres")
        String descricao,
        @NotNull(message = "Preço é obrigatório")
        @Positive(message = "Preço deve ser positivo")
        @Digits(integer = 8, fraction = 2, message = "Preço aceita até 8 dígitos inteiros e 2 casas decimais")
        BigDecimal preco,
        @NotNull(message = "Quantidade em estoque é obrigatória")
        @PositiveOrZero(message = "Quantidade em estoque não pode ser negativa")
        Integer quantidadeEmEstoque) {

    public Produto paraDominio() {
        return new Produto(codigo, nome, descricao, preco, quantidadeEmEstoque);
    }
}
