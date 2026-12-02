package com.senai.ecommercepedidosbreak.excecao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Mapa de exceções da Aula 09 em forma de teste: tipo, mensagem de negócio e causa preservada. */
class ExcecoesTest {

    @Test
    @DisplayName("Toda exceção de negócio checked descende de ECommerceException")
    void deveSeguirAHierarquia() {
        assertAll(
                () -> assertInstanceOf(ECommerceException.class, new ClienteNaoEncontradoException("1")),
                () -> assertInstanceOf(ECommerceException.class, new EstoqueInsuficienteException("P", 2, 1)),
                () -> assertInstanceOf(ECommerceException.class,
                        new PagamentoRecusadoException("Pix", BigDecimal.TEN, "motivo")),
                () -> assertInstanceOf(ECommerceException.class, new ImportacaoException("a.csv", new IOException())),
                () -> assertInstanceOf(ECommerceException.class, new ProdutoDuplicadoException("C", "N")),
                () -> assertInstanceOf(ECommerceException.class, new ProdutoNaoEncontradoException(1L)),
                () -> assertInstanceOf(ECommerceException.class, new PedidoNaoEncontradoException("PED-1")),
                () -> assertInstanceOf(RuntimeException.class, new RepositorioException("falha")));
    }

    @Test
    @DisplayName("ClienteNaoEncontradoException guarda o documento ou o id")
    void deveDescreverClienteNaoEncontrado() {
        ClienteNaoEncontradoException porDocumento = new ClienteNaoEncontradoException("123");
        ClienteNaoEncontradoException porId = new ClienteNaoEncontradoException(7L);
        assertAll(
                () -> assertEquals("123", porDocumento.getDocumento()),
                () -> assertNull(porDocumento.getId()),
                () -> assertTrue(porDocumento.getMessage().contains("'123'")),
                () -> assertEquals(Long.valueOf(7L), porId.getId()),
                () -> assertNull(porId.getDocumento()),
                () -> assertTrue(porId.getMessage().contains("Cliente 7")));
    }

    @Test
    @DisplayName("EstoqueInsuficienteException muda a mensagem quando não resta nada")
    void deveDescreverEstoqueInsuficiente() {
        EstoqueInsuficienteException parcial = new EstoqueInsuficienteException("Mouse", 5, 2);
        EstoqueInsuficienteException esgotado = new EstoqueInsuficienteException("Mouse", 5, 0);
        assertAll(
                () -> assertTrue(parcial.getMessage().contains("pediu 5, mas restam 2")),
                () -> assertTrue(esgotado.getMessage().contains("esgotado ou indisponível")),
                () -> assertEquals("Mouse", parcial.getProduto()),
                () -> assertEquals(5, parcial.getQuantidadeSolicitada()),
                () -> assertEquals(2, parcial.getQuantidadeDisponivel()));
    }

    @Test
    @DisplayName("PagamentoRecusadoException guarda os dados e preserva a causa quando existe")
    void deveDescreverPagamentoRecusado() {
        IOException causa = new IOException("timeout");
        PagamentoRecusadoException semCausa = new PagamentoRecusadoException("Pix", BigDecimal.TEN, "sem saldo");
        PagamentoRecusadoException comCausa = new PagamentoRecusadoException("Cartão", BigDecimal.ONE, "fora do ar", causa);
        assertAll(
                () -> assertEquals("Pix", semCausa.getFormaPagamento()),
                () -> assertEquals(BigDecimal.TEN, semCausa.getValor()),
                () -> assertEquals("sem saldo", semCausa.getMotivo()),
                () -> assertNull(semCausa.getCause()),
                () -> assertTrue(semCausa.getMessage().contains("sem saldo")),
                () -> assertSame(causa, comCausa.getCause()),
                () -> assertEquals("fora do ar", comCausa.getMotivo()));
    }

    @Test
    @DisplayName("ImportacaoException guarda o arquivo e a causa original")
    void deveDescreverImportacao() {
        IOException causa = new IOException("disco");
        ImportacaoException e = new ImportacaoException("produtos.csv", causa);
        assertAll(
                () -> assertEquals("produtos.csv", e.getArquivo()),
                () -> assertSame(causa, e.getCause()),
                () -> assertTrue(e.getMessage().contains("produtos.csv")));
    }

    @Test
    @DisplayName("Exceções de produto e pedido trazem o identificador e uma mensagem de negócio")
    void deveDescreverExcecoesDeCadastro() {
        ProdutoDuplicadoException duplicado = new ProdutoDuplicadoException("COD-1", "Mouse");
        ProdutoNaoEncontradoException produto = new ProdutoNaoEncontradoException(9L);
        PedidoNaoEncontradoException pedido = new PedidoNaoEncontradoException("PED-2026-00009");
        assertAll(
                () -> assertEquals("COD-1", duplicado.getCodigo()),
                () -> assertEquals("Mouse", duplicado.getNome()),
                () -> assertTrue(duplicado.getMessage().contains("COD-1")),
                () -> assertEquals(Long.valueOf(9L), produto.getId()),
                () -> assertTrue(produto.getMessage().contains("Produto 9")),
                () -> assertEquals("PED-2026-00009", pedido.getNumero()),
                () -> assertTrue(pedido.getMessage().contains("PED-2026-00009")));
    }

    @Test
    @DisplayName("RepositorioException preserva a causa original (Aula 12)")
    void devePreservarACausa() {
        RuntimeException causa = new RuntimeException("sql");
        RepositorioException e = new RepositorioException("Falha ao gravar", causa);
        assertAll(
                () -> assertSame(causa, e.getCause()),
                () -> assertEquals("Falha ao gravar", e.getMessage()),
                () -> assertNull(new RepositorioException("sem causa").getCause()));
    }
}
