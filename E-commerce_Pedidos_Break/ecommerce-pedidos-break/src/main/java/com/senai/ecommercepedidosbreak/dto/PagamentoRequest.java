package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.pagamento.Boleto;
import com.senai.ecommercepedidosbreak.modelo.pagamento.CartaoCredito;
import com.senai.ecommercepedidosbreak.modelo.pagamento.FormaPagamento;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Pix;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entrada do POST /pedidos/{numero}/pagamento. Os campos específicos de cada forma (chave Pix, cartão,
 * vencimento) são conferidos pelo próprio domínio (Aula 09) ao montar a forma de pagamento.
 * O cartão vai mascarado, terminando em 4 dígitos (como **** 1234): a API nunca recebe o número inteiro.
 */
public record PagamentoRequest(
        @NotNull(message = "Tipo de pagamento é obrigatório (PIX, CARTAO ou BOLETO)")
        TipoPagamento tipo,
        @NotNull(message = "Valor é obrigatório")
        @Positive(message = "Valor deve ser positivo")
        BigDecimal valor,
        String chavePix,
        String numeroCartao,
        String bandeira,
        Integer parcelas,
        LocalDate vencimento) {

    public FormaPagamento paraDominio() {
        return switch (tipo) {
            case PIX -> new Pix(valor, chavePix);
            case CARTAO -> new CartaoCredito(valor, numeroCartao, bandeira, parcelas == null ? 1 : parcelas);
            case BOLETO -> new Boleto(valor, vencimento);
        };
    }
}
