package com.senai.ecommercepedidosbreak.fluxo;

import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import com.senai.ecommercepedidosbreak.modelo.pagamento.CartaoCredito;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Pix;
import com.senai.ecommercepedidosbreak.repositorio.ClienteRepository;
import com.senai.ecommercepedidosbreak.repositorio.PedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import com.senai.ecommercepedidosbreak.servico.EmissorDeComprovante;
import com.senai.ecommercepedidosbreak.servico.PedidoServico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Fluxo de pagamento com dublês SÓ onde o colaborador real é inviável (Aula 11):
 * os repositórios (o banco tem o seu próprio teste, em persistencia/) e o emissor de comprovante.
 * Cliente, Produto, Pedido, ItemPedido e a forma de pagamento são objetos reais.
 */
@ExtendWith(MockitoExtension.class)
class PagamentoFluxoIT {

    private static final String NUMERO = "PED-2026-00001";

    @Mock
    PedidoRepository pedidos;
    @Mock
    ProdutoRepository produtos;
    @Mock
    ClienteRepository clientes;
    @Mock
    EmissorDeComprovante comprovanteMock;

    private Cliente ana;
    private Produto notebook;
    private Pedido pedido;

    @BeforeEach
    void prepararCenario() throws Exception {
        ana = new Cliente("Ana Souza", "12345678900", "ana@email.com");
        notebook = new Produto("NOT-001", "Notebook", new BigDecimal("3000.00"), 5);
        pedido = new Pedido(NUMERO, ana);
        pedido.adicionarItem(notebook, 2);
    }

    @Test
    @DisplayName("Deve marcar o pedido como PAGO e entregar ao comprovante exatamente o pedido pago (mock)")
    void deveMarcarComoPagoEEmitirComprovante() throws Exception {
        PedidoServico servico = new PedidoServico(pedidos, produtos, clientes, comprovanteMock);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        when(pedidos.save(pedido)).thenReturn(pedido);

        Pedido resultado = servico.pagar(NUMERO, new Pix(new BigDecimal("6000.00"), "ana@email.com"));

        ArgumentCaptor<Pedido> emitido = ArgumentCaptor.forClass(Pedido.class);
        verify(comprovanteMock).emitir(emitido.capture());
        assertAll(
                () -> assertEquals(SituacaoPedido.PAGO, resultado.getSituacao()),
                () -> assertSame(pedido, emitido.getValue()),
                () -> assertEquals(0, new BigDecimal("6000.00").compareTo(emitido.getValue().calcularValorTotal())),
                () -> assertEquals("Pix", emitido.getValue().getNomeDaFormaDePagamento()),
                () -> assertEquals(3, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Pagamento recusado mantém tudo como estava e nada é gravado nem emitido (mock com never)")
    void deveManterEstadoQuandoRecusado() throws Exception {
        PedidoServico servico = new PedidoServico(pedidos, produtos, clientes, comprovanteMock);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        CartaoCredito recusado = new CartaoCredito(new BigDecimal("6000.00"), "**** 0000", "Visa", 1);

        assertThrows(PagamentoRecusadoException.class, () -> servico.pagar(NUMERO, recusado));

        assertAll(
                () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
                () -> assertEquals(1, pedido.getItens().size()),
                () -> assertEquals(3, notebook.getQuantidadeEmEstoque()));
        verify(pedidos, never()).save(any());
        verify(comprovanteMock, never()).emitir(any());
    }

    @Test
    @DisplayName("Com o Fake: só o pedido efetivamente pago gera comprovante, mesmo após uma recusa")
    void deveEmitirComprovanteSomenteDoPagamentoAprovado() throws Exception {
        EmissorDeComprovanteFake fake = new EmissorDeComprovanteFake();
        PedidoServico servico = new PedidoServico(pedidos, produtos, clientes, fake);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        when(pedidos.save(pedido)).thenReturn(pedido);
        CartaoCredito recusado = new CartaoCredito(new BigDecimal("6000.00"), "**** 0000", "Visa", 1);

        assertThrows(PagamentoRecusadoException.class, () -> servico.pagar(NUMERO, recusado));
        assertTrue(fake.getNumerosEmitidos().isEmpty());

        servico.pagar(NUMERO, new Pix(new BigDecimal("6000.00"), "ana@email.com"));

        assertAll(
                () -> assertEquals(1, fake.getNumerosEmitidos().size()),
                () -> assertEquals(NUMERO, fake.getNumerosEmitidos().get(0)),
                () -> assertEquals(SituacaoPedido.PAGO, pedido.getSituacao()));
    }
}
