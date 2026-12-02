package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.repositorio.ClienteRepository;
import com.senai.ecommercepedidosbreak.repositorio.PedidoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServicoTest {

    @Mock
    ClienteRepository clientes;
    @Mock
    PedidoRepository pedidos;
    @InjectMocks
    ClienteServico servico;

    private static Cliente clienteComId(Long id, String documento, String email) {
        Cliente cliente = new Cliente("Ana Souza", documento, email);
        ReflectionTestUtils.setField(cliente, "id", id);
        return cliente;
    }

    @Test
    @DisplayName("Deve cadastrar guardando o CPF só com dígitos")
    void deveCadastrar() {
        when(clientes.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        Cliente salvo = servico.cadastrar("Ana Souza", "123.456.789-00", "ana@email.com", null);

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clientes).save(captor.capture());
        assertAll(
                () -> assertSame(salvo, captor.getValue()),
                () -> assertEquals("12345678900", captor.getValue().getDocumento()));
    }

    @Test
    @DisplayName("Deve recusar documento duplicado sem gravar")
    void deveRecusarDocumentoDuplicado() {
        when(clientes.existsByDocumento("12345678900")).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servico.cadastrar("Ana", "123.456.789-00", "ana@email.com", null));

        assertTrue(e.getMessage().contains("Já existe um cliente"));
        verify(clientes, never()).save(any());
    }

    @Test
    @DisplayName("Deve recusar e-mail duplicado sem gravar")
    void deveRecusarEmailDuplicado() {
        when(clientes.existsByEmail("ana@email.com")).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servico.cadastrar("Ana", "12345678900", "ana@email.com", null));

        assertTrue(e.getMessage().contains("e-mail"));
        verify(clientes, never()).save(any());
    }

    @Test
    @DisplayName("Deve buscar por documento e por id, e lançar exceção quando não existe")
    void deveBuscar() throws Exception {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        when(clientes.findByDocumento("12345678900")).thenReturn(Optional.of(ana));
        when(clientes.findByDocumento("99999999999")).thenReturn(Optional.empty());
        when(clientes.findById(1L)).thenReturn(Optional.of(ana));
        when(clientes.findById(2L)).thenReturn(Optional.empty());

        assertAll(
                () -> assertSame(ana, servico.buscarPorDocumento("123.456.789-00")),
                () -> assertSame(ana, servico.buscarPorId(1L)),
                () -> assertThrows(ClienteNaoEncontradoException.class,
                        () -> servico.buscarPorDocumento("999.999.999-99")),
                () -> assertThrows(ClienteNaoEncontradoException.class, () -> servico.buscarPorId(2L)),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.buscarPorId(null)));
    }

    @Test
    @DisplayName("Deve listar todos e buscar por trecho do nome")
    void deveListar() {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        when(clientes.findAll()).thenReturn(List.of(ana));
        when(clientes.findByNomeContainingIgnoreCase("ana")).thenReturn(List.of(ana));

        assertAll(
                () -> assertEquals(1, servico.listarTodos().size()),
                () -> assertEquals(1, servico.buscarPorNome("ana").size()),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.buscarPorNome(" ")));
    }

    @Test
    @DisplayName("Deve atualizar cliente existente")
    void deveAtualizar() throws Exception {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        when(clientes.existsById(1L)).thenReturn(true);
        when(clientes.findByEmail("ana@email.com")).thenReturn(Optional.of(ana));   // é ela mesma: permitido
        when(clientes.saveAndFlush(ana)).thenReturn(ana);

        assertSame(ana, servico.atualizar(ana));
    }

    @Test
    @DisplayName("Deve recusar atualização sem id, sem gravar")
    void deveRecusarAtualizacaoSemId() {
        Cliente semId = new Cliente("Ana", "12345678900", "ana@email.com");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> servico.atualizar(semId));

        assertTrue(e.getMessage().contains("sem id"));
        verify(clientes, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Deve recusar atualização de cliente que não existe (nunca finge que gravou)")
    void deveRecusarAtualizacaoDeInexistente() {
        Cliente fantasma = clienteComId(99L, "12345678900", "ana@email.com");
        when(clientes.existsById(99L)).thenReturn(false);

        assertThrows(ClienteNaoEncontradoException.class, () -> servico.atualizar(fantasma));

        verify(clientes, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Deve recusar e-mail que já pertence a outro cliente")
    void deveRecusarEmailDeOutroCliente() {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        Cliente bruno = clienteComId(2L, "98765432100", "ana@email.com");
        when(clientes.existsById(1L)).thenReturn(true);
        when(clientes.findByEmail("ana@email.com")).thenReturn(Optional.of(bruno));

        assertThrows(IllegalArgumentException.class, () -> servico.atualizar(ana));

        verify(clientes, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Deve traduzir conflito de versão e violação de integridade em RepositorioException")
    void deveTraduzirFalhasDaAtualizacao() {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        when(clientes.existsById(1L)).thenReturn(true);
        when(clientes.findByEmail("ana@email.com")).thenReturn(Optional.empty());
        when(clientes.saveAndFlush(ana))
                .thenThrow(new ObjectOptimisticLockingFailureException("versão", new RuntimeException("causa")))
                .thenThrow(new DataIntegrityViolationException("duplicado"));

        RepositorioException conflito = assertThrows(RepositorioException.class, () -> servico.atualizar(ana));
        RepositorioException integridade = assertThrows(RepositorioException.class, () -> servico.atualizar(ana));

        assertAll(
                () -> assertTrue(conflito.getMessage().contains("alterado por outra pessoa")),
                () -> assertInstanceOf(ObjectOptimisticLockingFailureException.class, conflito.getCause()),
                () -> assertTrue(integridade.getMessage().contains("Falha ao gravar")),
                () -> assertInstanceOf(DataIntegrityViolationException.class, integridade.getCause()));
    }

    @Test
    @DisplayName("Deve remover cliente sem pedidos")
    void deveRemoverClienteSemPedidos() throws Exception {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        when(clientes.findById(1L)).thenReturn(Optional.of(ana));
        when(pedidos.existsByClienteId(1L)).thenReturn(false);

        servico.remover(1L);

        verify(clientes).delete(ana);
        verify(clientes).flush();
    }

    @Test
    @DisplayName("RESTRICT: deve recusar remover cliente com pedidos, sem apagar nada")
    void deveRecusarRemoverClienteComPedidos() {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        when(clientes.findById(1L)).thenReturn(Optional.of(ana));
        when(pedidos.existsByClienteId(1L)).thenReturn(true);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> servico.remover(1L));

        assertTrue(e.getMessage().contains("tem pedidos"));
        verify(clientes, never()).delete(any());
    }

    @Test
    @DisplayName("Deve traduzir a recusa da chave estrangeira em mensagem de negócio")
    void deveTraduzirRecusaDaChaveEstrangeira() {
        Cliente ana = clienteComId(1L, "12345678900", "ana@email.com");
        when(clientes.findById(1L)).thenReturn(Optional.of(ana));
        when(pedidos.existsByClienteId(1L)).thenReturn(false);
        org.mockito.Mockito.doThrow(new DataIntegrityViolationException("fk")).when(clientes).flush();

        RepositorioException e = assertThrows(RepositorioException.class, () -> servico.remover(1L));

        assertAll(
                () -> assertTrue(e.getMessage().contains("tem pedidos")),
                () -> assertFalse(e.getMessage().contains("fk")),
                () -> assertInstanceOf(DataIntegrityViolationException.class, e.getCause()));
    }

    @Test
    @DisplayName("Deve recusar remover cliente inexistente ou com id nulo")
    void deveRecusarRemoverInexistente() {
        when(clientes.findById(5L)).thenReturn(Optional.empty());

        assertAll(
                () -> assertThrows(ClienteNaoEncontradoException.class, () -> servico.remover(5L)),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.remover(null)));
        verify(clientes, never()).delete(any());
    }
}
