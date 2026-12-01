package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import com.senai.ecommercepedidosbreak.excecao.PedidoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import com.senai.ecommercepedidosbreak.modelo.pagamento.CartaoCredito;
import com.senai.ecommercepedidosbreak.modelo.pagamento.Pix;
import com.senai.ecommercepedidosbreak.repositorio.ClienteRepository;
import com.senai.ecommercepedidosbreak.repositorio.PedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import com.senai.ecommercepedidosbreak.servico.PedidoServico.ItemSolicitado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServicoTest {

    private static final String NUMERO = "PED-2026-00001";

    @Mock
    PedidoRepository pedidos;
    @Mock
    ProdutoRepository produtos;
    @Mock
    ClienteRepository clientes;
    @Mock
    EmissorDeComprovante comprovantes;
    @InjectMocks
    PedidoServico servico;

    private Cliente ana;
    private Produto notebook;
    private Produto mouse;

    @BeforeEach
    void prepararCenario() {
        ana = new Cliente("Ana Souza", "12345678900", "ana@email.com");
        notebook = new Produto("NOT-001", "Notebook", new BigDecimal("3000.00"), 5);
        mouse = new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10);
    }

    private Pedido pedidoComNotebook(int quantidade) throws Exception {
        Pedido pedido = new Pedido(NUMERO, ana);
        pedido.adicionarItem(notebook, quantidade);
        return pedido;
    }

    // ---------------------------------------------------------------- criar

    @Test
    @DisplayName("Deve criar o pedido com os itens, reservar o estoque e gravar uma vez")
    void deveCriarPedido() throws Exception {
        when(clientes.findByDocumento("12345678900")).thenReturn(Optional.of(ana));
        when(produtos.findById(1L)).thenReturn(Optional.of(notebook));
        when(produtos.findById(2L)).thenReturn(Optional.of(mouse));
        when(pedidos.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        Pedido criado = servico.criar("123.456.789-00",
                List.of(new ItemSolicitado(1L, 2), new ItemSolicitado(2L, 3)));

        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidos).save(captor.capture());
        assertAll(
                () -> assertSame(criado, captor.getValue()),
                () -> assertTrue(criado.getNumero().matches("PED-\\d{4}-\\d{5}")),
                () -> assertEquals(SituacaoPedido.ABERTO, criado.getSituacao()),
                () -> assertEquals(2, criado.getItens().size()),
                () -> assertEquals(0, new BigDecimal("6300.00").compareTo(criado.calcularValorTotal())),
                () -> assertEquals(3, notebook.getQuantidadeEmEstoque()),
                () -> assertEquals(7, mouse.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve recusar pedido sem itens, sem tocar em nenhum repositório")
    void deveRecusarPedidoSemItens() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> servico.criar("12345678900", List.of())),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.criar("12345678900", null)));
        verifyNoInteractions(pedidos, produtos, clientes, comprovantes);
    }

    @Test
    @DisplayName("Deve recusar cliente inexistente sem gravar nada")
    void deveRecusarClienteInexistente() {
        when(clientes.findByDocumento("99999999999")).thenReturn(Optional.empty());

        assertThrows(ClienteNaoEncontradoException.class,
                () -> servico.criar("999.999.999-99", List.of(new ItemSolicitado(1L, 1))));

        verify(pedidos, never()).save(any());
    }

    @Test
    @DisplayName("Deve recusar produto inexistente sem gravar nada")
    void deveRecusarProdutoInexistente() {
        when(clientes.findByDocumento("12345678900")).thenReturn(Optional.of(ana));
        when(produtos.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ProdutoNaoEncontradoException.class,
                () -> servico.criar("12345678900", List.of(new ItemSolicitado(404L, 1))));

        verify(pedidos, never()).save(any());
    }

    @Test
    @DisplayName("Deve recusar estoque insuficiente no segundo item e não gravar o pedido pela metade")
    void deveRecusarEstoqueInsuficienteNoMeioDoLaco() {
        when(clientes.findByDocumento("12345678900")).thenReturn(Optional.of(ana));
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(produtos.findById(2L)).thenReturn(Optional.of(notebook));

        EstoqueInsuficienteException e = assertThrows(EstoqueInsuficienteException.class,
                () -> servico.criar("12345678900",
                        List.of(new ItemSolicitado(1L, 2), new ItemSolicitado(2L, 6))));

        assertAll(
                () -> assertEquals(5, e.getQuantidadeDisponivel()),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
        verify(pedidos, never()).save(any());
    }

    @Test
    @DisplayName("Deve falhar com RepositorioException se não achar um número de pedido livre")
    void deveFalharSemNumeroLivre() {
        when(clientes.findByDocumento("12345678900")).thenReturn(Optional.of(ana));
        when(pedidos.existsByNumero(anyString())).thenReturn(true);

        assertThrows(RepositorioException.class,
                () -> servico.criar("12345678900", List.of(new ItemSolicitado(1L, 1))));

        verify(pedidos, never()).save(any());
    }

    // ---------------------------------------------------------------- pagar

    @Test
    @DisplayName("Deve pagar com Pix, gravar como PAGO e emitir o comprovante depois")
    void devePagar() throws Exception {
        Pedido pedido = pedidoComNotebook(2);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        when(pedidos.save(pedido)).thenReturn(pedido);

        Pedido pago = servico.pagar(NUMERO, new Pix(new BigDecimal("6000.00"), "ana@email.com"));

        assertEquals(SituacaoPedido.PAGO, pago.getSituacao());
        verify(pedidos).save(pedido);
        verify(comprovantes).emitir(pedido);
    }

    @Test
    @DisplayName("Pagamento recusado: não grava e NÃO emite comprovante")
    void deveNaoGravarNemEmitirComprovanteQuandoRecusado() throws Exception {
        Pedido pedido = pedidoComNotebook(1);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        CartaoCredito recusado = new CartaoCredito(new BigDecimal("3000.00"), "**** 0000", "Visa", 1);

        assertThrows(PagamentoRecusadoException.class, () -> servico.pagar(NUMERO, recusado));

        assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao());
        verify(pedidos, never()).save(any());
        verify(comprovantes, never()).emitir(any());
    }

    @Test
    @DisplayName("Deve recusar pagar pedido inexistente sem emitir comprovante")
    void deveRecusarPagarPedidoInexistente() {
        when(pedidos.buscarComItensPorNumero("PED-0")).thenReturn(Optional.empty());

        assertThrows(PedidoNaoEncontradoException.class,
                () -> servico.pagar("PED-0", new Pix(BigDecimal.TEN, "ana@email.com")));

        verifyNoInteractions(comprovantes);
    }

    // ----------------------------------------------- enviar, cancelar, excluir

    @Test
    @DisplayName("Deve enviar pedido pago")
    void deveEnviar() throws Exception {
        Pedido pedido = pedidoComNotebook(1);
        pedido.pagar(new Pix(new BigDecimal("3000.00"), "ana@email.com"));
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        when(pedidos.save(pedido)).thenReturn(pedido);

        assertEquals(SituacaoPedido.ENVIADO, servico.enviar(NUMERO).getSituacao());
    }

    @Test
    @DisplayName("Deve cancelar o pedido e devolver o estoque")
    void deveCancelar() throws Exception {
        Pedido pedido = pedidoComNotebook(2);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        when(pedidos.save(pedido)).thenReturn(pedido);

        Pedido cancelado = servico.cancelar(NUMERO);

        assertAll(
                () -> assertEquals(SituacaoPedido.CANCELADO, cancelado.getSituacao()),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve excluir pedido ABERTO devolvendo o estoque reservado")
    void deveExcluirPedidoAberto() throws Exception {
        Pedido pedido = pedidoComNotebook(2);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));

        servico.excluir(NUMERO);

        assertEquals(5, notebook.getQuantidadeEmEstoque());
        verify(pedidos).delete(pedido);
    }

    @Test
    @DisplayName("Deve excluir pedido já CANCELADO")
    void deveExcluirPedidoCancelado() throws Exception {
        Pedido pedido = pedidoComNotebook(2);
        pedido.cancelar();
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));

        servico.excluir(NUMERO);

        verify(pedidos).delete(pedido);
    }

    @Test
    @DisplayName("Pedido pago não se exclui: deve recusar e orientar a cancelar")
    void deveRecusarExcluirPedidoPago() throws Exception {
        Pedido pedido = pedidoComNotebook(1);
        pedido.pagar(new Pix(new BigDecimal("3000.00"), "ana@email.com"));
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> servico.excluir(NUMERO));

        assertAll(
                () -> assertTrue(e.getMessage().contains("cancele-o")),
                () -> assertEquals(SituacaoPedido.PAGO, pedido.getSituacao()));
        verify(pedidos, never()).delete(any());
    }

    // ---------------------------------------------------------------- consultas

    @Test
    @DisplayName("Deve buscar por número e lançar exceção quando não existe")
    void deveBuscar() throws Exception {
        Pedido pedido = pedidoComNotebook(1);
        when(pedidos.buscarComItensPorNumero(NUMERO)).thenReturn(Optional.of(pedido));
        when(pedidos.buscarComItensPorNumero("PED-X")).thenReturn(Optional.empty());

        assertAll(
                () -> assertSame(pedido, servico.buscar(NUMERO)),
                () -> assertThrows(PedidoNaoEncontradoException.class, () -> servico.buscar("PED-X")),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.buscar(" ")));
    }

    @Test
    @DisplayName("Deve listar por cliente e por situação")
    void deveListar() throws Exception {
        Pedido pedido = pedidoComNotebook(1);
        when(pedidos.buscarComItensPorCliente(1L)).thenReturn(List.of(pedido));
        when(pedidos.findBySituacao(SituacaoPedido.ABERTO)).thenReturn(List.of(pedido));

        assertAll(
                () -> assertEquals(1, servico.listarPorCliente(1L).size()),
                () -> assertEquals(1, servico.listarPorSituacao(SituacaoPedido.ABERTO).size()),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.listarPorCliente(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.listarPorSituacao(null)));
    }
}
