package com.senai.ecommercepedidosbreak.modelo.pagamento;

import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CartaoCreditoTest {

    private static CartaoCredito cartaoTerminadoEm(String finalDoCartao) {
        return new CartaoCredito(new BigDecimal("300.00"), "**** " + finalDoCartao, "Visa", 3);
    }

    @Test
    @DisplayName("Deve aprovar cartão válido e registrar a data do pagamento")
    void deveAprovarCartaoValido() throws Exception {
        CartaoCredito cartao = cartaoTerminadoEm("1234");
        cartao.processar();
        assertAll(
                () -> assertEquals("Visa", cartao.getBandeira()),
                () -> assertEquals(3, cartao.getQuantidadeDeParcelas()),
                () -> assertEquals("Cartão de crédito", cartao.getNomeDaForma()),
                () -> assertNotNull(cartao.getDataDoPagamento()),
                () -> assertTrue(cartao.getResumo().contains("3x no Visa")));
    }

    @Test
    @DisplayName("Deve recusar quando a operadora não autoriza (final 0000)")
    void deveRecusarCartaoNaoAutorizado() {
        CartaoCredito cartao = cartaoTerminadoEm("0000");
        PagamentoRecusadoException e = assertThrows(PagamentoRecusadoException.class, cartao::processar);
        assertAll(
                () -> assertEquals("Cartão de crédito", e.getFormaPagamento()),
                () -> assertEquals(0, new BigDecimal("300.00").compareTo(e.getValor())),
                () -> assertTrue(e.getMotivo().contains("não autorizou")),
                () -> assertNull(e.getCause()),
                () -> assertNull(cartao.getDataDoPagamento()));
    }

    @Test
    @DisplayName("Deve recusar preservando a causa quando a operadora está fora do ar (final 9999)")
    void deveRecusarQuandoOperadoraForaDoAr() {
        CartaoCredito cartao = cartaoTerminadoEm("9999");
        PagamentoRecusadoException e = assertThrows(PagamentoRecusadoException.class, cartao::processar);
        assertAll(
                () -> assertTrue(e.getMotivo().contains("não foi possível contatar a operadora")),
                () -> assertInstanceOf(IOException.class, e.getCause()),
                () -> assertTrue(e.getCause().getMessage().contains("Timeout")),
                () -> assertNull(cartao.getDataDoPagamento()));
    }

    @Test
    @DisplayName("Deve rejeitar número sem 4 dígitos finais, bandeira vazia e parcelas fora de 1 a 12")
    void deveRejeitarDadosInvalidos() {
        BigDecimal valor = new BigDecimal("100.00");
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new CartaoCredito(valor, "**** 12", "Visa", 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new CartaoCredito(valor, " ", "Visa", 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new CartaoCredito(valor, "**** 1234", " ", 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new CartaoCredito(valor, "**** 1234", "Visa", 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new CartaoCredito(valor, "**** 1234", "Visa", 13)));
    }

    @Test
    @DisplayName("Deve aceitar os limites de parcelas (1 e 12)")
    void deveAceitarLimitesDeParcelas() {
        BigDecimal valor = new BigDecimal("100.00");
        assertAll(
                () -> assertEquals(1, new CartaoCredito(valor, "**** 1234", "Visa", 1).getQuantidadeDeParcelas()),
                () -> assertEquals(12, new CartaoCredito(valor, "**** 1234", "Visa", 12).getQuantidadeDeParcelas()));
    }

    @Test
    @DisplayName("Deve permitir trocar número, bandeira e parcelas com validação")
    void deveAlterarComValidacao() {
        CartaoCredito cartao = cartaoTerminadoEm("1234");
        cartao.setNumeroMascarado("**** 5678");
        cartao.setBandeira("Master");
        cartao.setQuantidadeDeParcelas(6);
        assertAll(
                () -> assertEquals("Master", cartao.getBandeira()),
                () -> assertEquals(6, cartao.getQuantidadeDeParcelas()),
                () -> assertThrows(IllegalArgumentException.class, () -> cartao.setNumeroMascarado("abc")));
    }
}
