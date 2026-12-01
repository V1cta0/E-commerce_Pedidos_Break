package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.modelo.pagamento.CartaoCredito;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Pix;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private Cliente cliente;
    private Produto notebook;
    private Produto mouse;
    private Pedido pedido;

    @BeforeEach
    void prepararCenario() {
        cliente = new Cliente("Ana Souza", "12345678900", "ana@email.com");
        notebook = new Produto("NOT-001", "Notebook", new BigDecimal("3000.00"), 5);
        mouse = new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10);
        pedido = new Pedido("PED-2026-00001", cliente);
    }

    private Pix pixDoValor(String valor) {
        return new Pix(new BigDecimal(valor), "ana@email.com");
    }

    @Test
    @DisplayName("Deve nascer ABERTO, sem itens, com total zero e data preenchida")
    void deveNascerAberto() {
        assertAll(
                () -> assertEquals("PED-2026-00001", pedido.getNumero()),
                () -> assertSame(cliente, pedido.getCliente()),
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
                () -> assertTrue(pedido.getItens().isEmpty()),
                () -> assertEquals(0, BigDecimal.ZERO.compareTo(pedido.calcularValorTotal())),
                () -> assertNotNull(pedido.getData()),
                () -> assertNull(pedido.getId()),
                () -> assertNull(pedido.getFormaPagamento()),
                () -> assertNull(pedido.getNomeDaFormaDePagamento()),
                () -> assertNull(pedido.getDataDoPagamento()));
    }

    @Test
    @DisplayName("Deve rejeitar número em branco e cliente nulo")
    void deveRejeitarDadosInvalidosNaCriacao() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Pedido(" ", cliente)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pedido("PED-1", null)));
    }

    @Test
    @DisplayName("Deve adicionar item, baixar o estoque e somar o total")
    void deveAdicionarItensESomarTotal() throws EstoqueInsuficienteException {
        pedido.adicionarItem(notebook, 2);
        pedido.adicionarItem(mouse, 3);
        assertAll(
                () -> assertEquals(2, pedido.getItens().size()),
                () -> assertEquals(0, new BigDecimal("6300.00").compareTo(pedido.calcularValorTotal())),
                () -> assertEquals(3, notebook.getQuantidadeEmEstoque()),
                () -> assertEquals(7, mouse.getQuantidadeEmEstoque()),
                () -> assertSame(pedido, pedido.getItens().get(0).getPedido()));
    }

    @Test
    @DisplayName("Deve recusar item sem estoque, sem incluir o item e sem alterar o total")
    void deveRecusarItemSemEstoque() {
        assertThrows(EstoqueInsuficienteException.class, () -> pedido.adicionarItem(notebook, 6));
        assertAll(
                () -> assertTrue(pedido.getItens().isEmpty()),
                () -> assertEquals(0, BigDecimal.ZERO.compareTo(pedido.calcularValorTotal())),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve rejeitar produto nulo e quantidade inválida ao adicionar item")
    void deveRejeitarItemInvalido() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(null, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(notebook, 0)),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve devolver a lista de itens somente leitura")
    void deveDevolverListaImutavel() throws EstoqueInsuficienteException {
        pedido.adicionarItem(mouse, 1);
        assertThrows(UnsupportedOperationException.class, () -> pedido.getItens().clear());
    }

    @Test
    @DisplayName("Deve pagar com Pix, ficar PAGO e registrar a forma e a data do pagamento")
    void devePagarComPix() throws Exception {
        pedido.adicionarItem(notebook, 2);
        Pix pix = pixDoValor("6000.00");
        pedido.pagar(pix);
        assertAll(
                () -> assertEquals(SituacaoPedido.PAGO, pedido.getSituacao()),
                () -> assertSame(pix, pedido.getFormaPagamento()),
                () -> assertEquals("Pix", pedido.getNomeDaFormaDePagamento()),
                () -> assertNotNull(pedido.getDataDoPagamento()));
    }

    @Test
    @DisplayName("Deve manter o pedido ABERTO quando a operadora recusa o cartão")
    void deveManterAbertoQuandoCartaoRecusado() throws Exception {
        pedido.adicionarItem(mouse, 1);
        CartaoCredito recusado = new CartaoCredito(new BigDecimal("100.00"), "**** 0000", "Visa", 1);
        assertThrows(PagamentoRecusadoException.class, () -> pedido.pagar(recusado));
        assertAll(
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
                () -> assertNull(pedido.getFormaPagamento()),
                () -> assertNull(pedido.getNomeDaFormaDePagamento()));
    }

    @Test
    @DisplayName("Deve rejeitar pagamento de pedido sem itens")
    void deveRejeitarPagamentoSemItens() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> pedido.pagar(pixDoValor("10.00")));
        assertAll(
                () -> assertTrue(e.getMessage().contains("não tem itens")),
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()));
    }

    @Test
    @DisplayName("Deve rejeitar pagamento com valor diferente do total")
    void deveRejeitarValorDivergente() throws EstoqueInsuficienteException {
        pedido.adicionarItem(mouse, 2);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pedido.pagar(pixDoValor("199.99")));
        assertAll(
                () -> assertTrue(e.getMessage().contains("diferente do total")),
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()));
    }

    @Test
    @DisplayName("Deve rejeitar forma de pagamento nula")
    void deveRejeitarFormaNula() throws EstoqueInsuficienteException {
        pedido.adicionarItem(mouse, 1);
        assertThrows(IllegalArgumentException.class, () -> pedido.pagar(null));
    }

    @Test
    @DisplayName("Deve rejeitar segundo pagamento e novos itens depois de pago")
    void deveRejeitarOperacoesDepoisDePago() throws Exception {
        pedido.adicionarItem(mouse, 1);
        pedido.pagar(pixDoValor("100.00"));
        assertAll(
                () -> assertThrows(IllegalStateException.class, () -> pedido.pagar(pixDoValor("100.00"))),
                () -> assertThrows(IllegalStateException.class, () -> pedido.adicionarItem(notebook, 1)),
                () -> assertEquals(1, pedido.getItens().size()));
    }

    @Test
    @DisplayName("Deve rejeitar pagamento de pedido cancelado")
    void deveRejeitarPagamentoDePedidoCancelado() throws Exception {
        pedido.adicionarItem(mouse, 1);
        pedido.cancelar();
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> pedido.pagar(pixDoValor("100.00")));
        assertTrue(e.getMessage().contains("cancelado"));
    }

    @Test
    @DisplayName("Deve finalizar (enviar) somente pedido pago e com itens")
    void deveFinalizarSomenteSePago() throws Exception {
        assertThrows(IllegalStateException.class, () -> pedido.finalizar());
        pedido.adicionarItem(mouse, 1);
        assertThrows(IllegalStateException.class, () -> pedido.finalizar());
        pedido.pagar(pixDoValor("100.00"));
        pedido.finalizar();
        assertEquals(SituacaoPedido.ENVIADO, pedido.getSituacao());
    }

    @Test
    @DisplayName("Deve cancelar pedido aberto devolvendo o estoque reservado")
    void deveCancelarPedidoAbertoDevolvendoEstoque() throws EstoqueInsuficienteException {
        pedido.adicionarItem(notebook, 2);
        assertEquals(3, notebook.getQuantidadeEmEstoque());
        pedido.cancelar();
        assertAll(
                () -> assertEquals(SituacaoPedido.CANCELADO, pedido.getSituacao()),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve cancelar pedido pago em vez de excluí-lo")
    void deveCancelarPedidoPago() throws Exception {
        pedido.adicionarItem(mouse, 4);
        pedido.pagar(pixDoValor("400.00"));
        pedido.cancelar();
        assertAll(
                () -> assertEquals(SituacaoPedido.CANCELADO, pedido.getSituacao()),
                () -> assertEquals(10, mouse.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve rejeitar cancelamento repetido ou de pedido já enviado")
    void deveRejeitarCancelamentoInvalido() throws Exception {
        pedido.adicionarItem(mouse, 1);
        pedido.pagar(pixDoValor("100.00"));
        pedido.finalizar();
        IllegalStateException enviado = assertThrows(IllegalStateException.class, () -> pedido.cancelar());
        assertTrue(enviado.getMessage().contains("não pode mais ser cancelado"));

        Pedido outro = new Pedido("PED-2026-00002", cliente);
        outro.cancelar();
        IllegalStateException repetido = assertThrows(IllegalStateException.class, outro::cancelar);
        assertTrue(repetido.getMessage().contains("já está cancelado"));
    }

    @Test
    @DisplayName("Deve montar toString com número, cliente, situação e total")
    void deveMontarToString() throws EstoqueInsuficienteException {
        pedido.adicionarItem(mouse, 1);
        String texto = pedido.toString();
        assertAll(
                () -> assertTrue(texto.contains("PED-2026-00001")),
                () -> assertTrue(texto.contains("Ana Souza")),
                () -> assertTrue(texto.contains("ABERTO")),
                () -> assertTrue(texto.contains("100.00")));
    }

    @Test
    @DisplayName("Deve nascer sem versão e sem data de auditoria")
    void deveNascerSemVersaoNemAuditoria() {
        assertAll(
                () -> assertNull(pedido.getVersao()),
                () -> assertNull(pedido.getAtualizadoEm()));
    }
}
