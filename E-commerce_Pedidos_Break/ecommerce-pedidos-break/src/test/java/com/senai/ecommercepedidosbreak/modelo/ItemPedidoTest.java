package com.senai.ecommercepedidosbreak.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemPedidoTest {

    private Produto mouse;

    @BeforeEach
    void prepararCenario() {
        mouse = new Produto("MOU-001", "Mouse sem fio", new BigDecimal("120.00"), 20);
    }

    @Test
    @DisplayName("Deve calcular o subtotal como preço praticado vezes quantidade")
    void deveCalcularSubtotal() {
        ItemPedido item = new ItemPedido(mouse, 3);
        assertAll(
                () -> assertEquals(0, new BigDecimal("360.00").compareTo(item.calcularSubtotal())),
                () -> assertEquals(3, item.getQuantidade()),
                () -> assertSame(mouse, item.getProduto()),
                () -> assertNull(item.getId()),
                () -> assertNull(item.getPedido()));
    }

    @Test
    @DisplayName("Deve congelar o preço da data da venda mesmo se o produto mudar depois")
    void deveCongelarOPrecoPraticado() {
        ItemPedido item = new ItemPedido(mouse, 2);
        mouse.setPreco(new BigDecimal("150.00"));
        assertAll(
                () -> assertEquals(0, new BigDecimal("120.00").compareTo(item.getPrecoPraticado())),
                () -> assertEquals(0, new BigDecimal("240.00").compareTo(item.calcularSubtotal())));
    }

    @Test
    @DisplayName("Deve rejeitar produto nulo e quantidade zero ou negativa")
    void deveRejeitarDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new ItemPedido(null, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ItemPedido(mouse, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new ItemPedido(mouse, -2)));
    }

    @Test
    @DisplayName("Deve alterar a quantidade respeitando a validação")
    void deveAlterarQuantidade() {
        ItemPedido item = new ItemPedido(mouse, 1);
        item.setQuantidade(5);
        assertEquals(5, item.getQuantidade());
        assertThrows(IllegalArgumentException.class, () -> item.setQuantidade(0));
        assertEquals(5, item.getQuantidade());
    }

    @Test
    @DisplayName("Deve mostrar nome, quantidade e subtotal no toString")
    void deveMontarToString() {
        String texto = new ItemPedido(mouse, 2).toString();
        assertAll(
                () -> assertTrue(texto.contains("Mouse sem fio")),
                () -> assertTrue(texto.contains("x2")),
                () -> assertTrue(texto.contains("240.00")));
    }
}
