package com.senai.ecommercepedidosbreak.fluxo;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import com.senai.ecommercepedidosbreak.modelo.pagamento.CartaoCredito;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Pix;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste de integração do fluxo do pedido (Aula 11): objetos REAIS do começo ao fim, sem dublê.
 * Cada teste atravessa Cliente, Produto, Pedido, ItemPedido e a forma de pagamento.
 *
 * Regra descoberta ao escrever estes testes (e registrada em docs/TESTES.md): o estoque é RESERVADO
 * quando o item entra no pedido, não quando ele é pago. Logo, pagamento recusado mantém a reserva
 * (o cliente pode tentar de novo) e só o cancelamento devolve as unidades.
 */
class PedidoFluxoIT {

    private Cliente cliente;
    private Produto notebook;
    private Produto mouse;

    @BeforeEach
    void prepararCenario() {
        cliente = new Cliente("Ana Souza", "12345678900", "ana@email.com");
        notebook = new Produto("NOT-001", "Notebook", new BigDecimal("3000.00"), 5);
        mouse = new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10);
    }

    private static BigDecimal valor(String texto) {
        return new BigDecimal(texto);
    }

    @Test
    @DisplayName("Deve criar, somar e pagar um pedido, baixando o estoque")
    void deveExecutarFluxoCompletoDePedido() throws Exception {
        Pedido pedido = new Pedido("PED-2026-00001", cliente);          // Arrange
        pedido.adicionarItem(notebook, 2);                               // Act
        pedido.pagar(new Pix(valor("6000.00"), "ana@email.com"));

        assertAll(                                                       // Assert
                () -> assertEquals(0, valor("6000.00").compareTo(pedido.calcularValorTotal())),
                () -> assertEquals(SituacaoPedido.PAGO, pedido.getSituacao()),
                () -> assertEquals(3, notebook.getQuantidadeEmEstoque()),
                () -> assertEquals(1, pedido.getItens().size()),
                () -> assertEquals("Pix", pedido.getNomeDaFormaDePagamento()));
    }

    @Test
    @DisplayName("Deve somar pedido com vários produtos e baixar o estoque de cada um")
    void deveSomarPedidoComVariosProdutos() throws Exception {
        Pedido pedido = new Pedido("PED-2026-00002", cliente);
        pedido.adicionarItem(notebook, 1);
        pedido.adicionarItem(mouse, 3);
        pedido.pagar(new Pix(valor("3300.00"), "ana@email.com"));

        assertAll(
                () -> assertEquals(2, pedido.getItens().size()),
                () -> assertEquals(SituacaoPedido.PAGO, pedido.getSituacao()),
                () -> assertEquals(4, notebook.getQuantidadeEmEstoque()),
                () -> assertEquals(7, mouse.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve manter o pedido ABERTO e a reserva quando o cartão é recusado, e permitir pagar de novo")
    void devePermitirNovaTentativaDepoisDeRecusa() throws Exception {
        Pedido pedido = new Pedido("PED-2026-00003", cliente);
        pedido.adicionarItem(notebook, 2);
        CartaoCredito recusado = new CartaoCredito(valor("6000.00"), "**** 0000", "Visa", 1);

        assertThrows(PagamentoRecusadoException.class, () -> pedido.pagar(recusado));

        assertAll(
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
                () -> assertNull(pedido.getFormaPagamento()),
                () -> assertEquals(1, pedido.getItens().size()),
                () -> assertEquals(3, notebook.getQuantidadeEmEstoque()));   // reserva mantida

        pedido.pagar(new Pix(valor("6000.00"), "ana@email.com"));            // segunda tentativa
        assertAll(
                () -> assertEquals(SituacaoPedido.PAGO, pedido.getSituacao()),
                () -> assertEquals(3, notebook.getQuantidadeEmEstoque()));   // não baixa duas vezes
    }

    @Test
    @DisplayName("Deve recusar pagamento de pedido sem itens e não alterar nada")
    void deveRecusarPedidoSemItens() {
        Pedido pedido = new Pedido("PED-2026-00004", cliente);
        assertThrows(IllegalStateException.class, () -> pedido.pagar(new Pix(valor("10.00"), "ana@email.com")));
        assertAll(
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
                () -> assertTrue(pedido.getItens().isEmpty()),
                () -> assertNull(pedido.getFormaPagamento()));
    }

    @Test
    @DisplayName("Deve recusar item sem estoque no meio do fluxo e continuar utilizável")
    void deveContinuarUtilizavelAposEstoqueInsuficiente() throws Exception {
        Pedido pedido = new Pedido("PED-2026-00005", cliente);
        pedido.adicionarItem(mouse, 2);

        assertThrows(EstoqueInsuficienteException.class, () -> pedido.adicionarItem(notebook, 6));

        assertAll(
                () -> assertEquals(1, pedido.getItens().size()),
                () -> assertEquals(0, valor("200.00").compareTo(pedido.calcularValorTotal())),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));

        pedido.adicionarItem(notebook, 1);                                    // segue funcionando
        assertAll(
                () -> assertEquals(2, pedido.getItens().size()),
                () -> assertEquals(0, valor("3200.00").compareTo(pedido.calcularValorTotal())));
    }

    @Test
    @DisplayName("Deve devolver o estoque ao cancelar um pedido já pago")
    void deveDevolverEstoqueAoCancelar() throws Exception {
        Pedido pedido = new Pedido("PED-2026-00006", cliente);
        pedido.adicionarItem(notebook, 2);
        pedido.pagar(new Pix(valor("6000.00"), "ana@email.com"));

        pedido.cancelar();

        assertAll(
                () -> assertEquals(SituacaoPedido.CANCELADO, pedido.getSituacao()),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve percorrer o ciclo completo: criar, pagar e enviar")
    void devePercorrerCicloCompleto() throws Exception {
        Pedido pedido = new Pedido("PED-2026-00007", cliente);
        pedido.adicionarItem(mouse, 1);
        pedido.pagar(new Pix(valor("100.00"), "ana@email.com"));
        pedido.finalizar();

        assertAll(
                () -> assertEquals(SituacaoPedido.ENVIADO, pedido.getSituacao()),
                () -> assertEquals(9, mouse.getQuantidadeEmEstoque()),
                () -> assertThrows(IllegalStateException.class, () -> pedido.adicionarItem(mouse, 1)));
    }
}
