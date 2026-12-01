package com.senai.ecommercepedidosbreak.util;

import com.senai.ecommercepedidosbreak.modelo.ItemPedido;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PedidoUtilsTest {

    private static void assertValor(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real), "esperado " + esperado + " mas foi " + real);
    }

    private static List<ItemPedido> doisItens() {
        Produto mouse = new Produto("MOU-1", "Mouse", new BigDecimal("100.00"), 10);
        Produto teclado = new Produto("TEC-1", "Teclado", new BigDecimal("50.00"), 10);
        return List.of(new ItemPedido(mouse, 2), new ItemPedido(teclado, 1));
    }

    @Test
    @DisplayName("Deve gerar número no formato PED-ANO-99999 e rejeitar ano inválido")
    void deveGerarNumeroDoPedido() {
        assertAll(
                () -> assertTrue(PedidoUtils.gerarNumeroDoPedido(2026).matches("PED-2026-\\d{5}")),
                () -> assertThrows(IllegalArgumentException.class, () -> PedidoUtils.gerarNumeroDoPedido(0)));
    }

    @Test
    @DisplayName("Deve somar o subtotal e recusar lista vazia ou nula")
    void deveCalcularSubtotal() {
        assertAll(
                () -> assertValor("250.00", PedidoUtils.calcularSubtotal(doisItens())),
                () -> assertThrows(IllegalArgumentException.class, () -> PedidoUtils.calcularSubtotal(List.of())),
                () -> assertThrows(IllegalArgumentException.class, () -> PedidoUtils.calcularSubtotal(null)));
    }

    @Test
    @DisplayName("Frete: mínimo, por quilo arredondado para cima e grátis a partir de R$ 300")
    void deveCalcularFrete() {
        BigDecimal pouco = new BigDecimal("100.00");
        assertAll(
                () -> assertValor("15.00", PedidoUtils.calcularFrete(0.5, pouco)),
                () -> assertValor("24.00", PedidoUtils.calcularFrete(3, pouco)),
                () -> assertValor("24.00", PedidoUtils.calcularFrete(2.1, pouco)),
                () -> assertValor("0", PedidoUtils.calcularFrete(3, new BigDecimal("300.00"))),
                () -> assertValor("15.00", PedidoUtils.calcularFrete(1, new BigDecimal("299.99"))),
                () -> assertValor("15.00", PedidoUtils.calcularFrete(1, null)),
                () -> assertThrows(IllegalArgumentException.class, () -> PedidoUtils.calcularFrete(0, pouco)));
    }

    @Test
    @DisplayName("Desconto: percentual, teto de R$ 100 e validações")
    void deveCalcularDesconto() {
        assertAll(
                () -> assertValor("20.00", PedidoUtils.calcularDesconto(new BigDecimal("200.00"), BigDecimal.TEN)),
                () -> assertValor("100.00", PedidoUtils.calcularDesconto(new BigDecimal("1000.00"), new BigDecimal("50"))),
                () -> assertValor("0", PedidoUtils.calcularDesconto(new BigDecimal("200.00"), BigDecimal.ZERO)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> PedidoUtils.calcularDesconto(new BigDecimal("200.00"), new BigDecimal("100.01"))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> PedidoUtils.calcularDesconto(new BigDecimal("-1"), BigDecimal.TEN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> PedidoUtils.calcularDesconto(BigDecimal.TEN, new BigDecimal("-5"))));
    }

    @Test
    @DisplayName("Recibo deve listar os itens e fechar com o total")
    void deveMontarRecibo() {
        String recibo = PedidoUtils.montarRecibo(doisItens());
        assertAll(
                () -> assertTrue(recibo.contains("Mouse")),
                () -> assertTrue(recibo.contains("Teclado")),
                () -> assertTrue(recibo.endsWith("TOTAL: R$ 250.00")),
                () -> assertTrue(PedidoUtils.formatarLinhaDoRecibo("Mouse", 2, BigDecimal.TEN, BigDecimal.ONE)
                        .startsWith("Mouse")));
    }

    @Test
    @DisplayName("Deve normalizar nomes: espaços extras e iniciais maiúsculas")
    void deveNormalizarNome() {
        assertAll(
                () -> assertEquals("Ana Paula Souza", PedidoUtils.normalizarNome("  ana  paula souza ")),
                () -> assertEquals("João", PedidoUtils.normalizarNome("JOÃO")),
                () -> assertThrows(IllegalArgumentException.class, () -> PedidoUtils.normalizarNome(" ")));
    }
}
