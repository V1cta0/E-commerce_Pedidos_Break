package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ProdutoDuplicadoException;
import com.senai.ecommercepedidosbreak.excecao.ProdutoNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.RepositorioException;
import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.repositorio.ItemPedidoRepository;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServicoTest {

    @Mock
    ProdutoRepository produtos;
    @Mock
    ItemPedidoRepository itens;
    @InjectMocks
    ProdutoServico servico;

    private static Produto mouseComId(Long id) {
        Produto mouse = new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10);
        ReflectionTestUtils.setField(mouse, "id", id);
        return mouse;
    }

    @Test
    @DisplayName("Deve cadastrar produto novo")
    void deveCadastrar() throws Exception {
        Produto mouse = new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10);
        when(produtos.save(mouse)).thenReturn(mouse);

        assertSame(mouse, servico.cadastrar(mouse));
    }

    @Test
    @DisplayName("Deve recusar código ou nome duplicado sem gravar")
    void deveRecusarDuplicado() {
        Produto mouse = new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10);
        when(produtos.existsByCodigo("MOU-001")).thenReturn(true);

        assertThrows(ProdutoDuplicadoException.class, () -> servico.cadastrar(mouse));

        Produto outro = new Produto("MOU-002", "Mouse", new BigDecimal("100.00"), 10);
        when(produtos.existsByCodigo("MOU-002")).thenReturn(false);
        when(produtos.existsByNome("Mouse")).thenReturn(true);

        assertThrows(ProdutoDuplicadoException.class, () -> servico.cadastrar(outro));
        verify(produtos, never()).save(any());
    }

    @Test
    @DisplayName("Deve buscar por id e lançar exceção quando não existe")
    void deveBuscar() throws Exception {
        Produto mouse = mouseComId(1L);
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(produtos.findById(2L)).thenReturn(Optional.empty());

        assertAll(
                () -> assertSame(mouse, servico.buscar(1L)),
                () -> assertThrows(ProdutoNaoEncontradoException.class, () -> servico.buscar(2L)),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.buscar(null)));
    }

    @Test
    @DisplayName("Deve listar todos, só os ativos e por trecho do nome")
    void deveListar() {
        Produto mouse = mouseComId(1L);
        when(produtos.findAll()).thenReturn(List.of(mouse));
        when(produtos.findByAtivoTrue()).thenReturn(List.of(mouse));
        when(produtos.findByNomeContainingIgnoreCase("mou")).thenReturn(List.of(mouse));

        assertAll(
                () -> assertEquals(1, servico.listarTodos().size()),
                () -> assertEquals(1, servico.listarAtivos().size()),
                () -> assertEquals(1, servico.buscarPorNome("mou").size()),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.buscarPorNome("")));
    }

    @Test
    @DisplayName("Deve paginar a listagem de ativos e validar página e tamanho")
    @SuppressWarnings("unchecked")
    void devePaginar() {
        Page<Produto> pagina = org.mockito.Mockito.mock(Page.class);
        when(produtos.findByAtivoTrue(any(Pageable.class))).thenReturn(pagina);

        assertAll(
                () -> assertSame(pagina, servico.listarAtivos(0, 10)),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.listarAtivos(-1, 10)),
                () -> assertThrows(IllegalArgumentException.class, () -> servico.listarAtivos(0, 0)));
    }

    @Test
    @DisplayName("Deve atualizar produto existente")
    void deveAtualizar() throws Exception {
        Produto mouse = mouseComId(1L);
        when(produtos.existsById(1L)).thenReturn(true);
        when(produtos.saveAndFlush(mouse)).thenReturn(mouse);

        assertSame(mouse, servico.atualizar(mouse));
    }

    @Test
    @DisplayName("Deve recusar atualização sem id e de produto inexistente, sem gravar")
    void deveRecusarAtualizacaoInvalida() {
        Produto semId = new Produto("MOU-001", "Mouse", new BigDecimal("100.00"), 10);
        Produto fantasma = mouseComId(99L);
        when(produtos.existsById(99L)).thenReturn(false);

        IllegalArgumentException semIdErro = assertThrows(IllegalArgumentException.class, () -> servico.atualizar(semId));
        assertTrue(semIdErro.getMessage().contains("sem id"));
        assertThrows(ProdutoNaoEncontradoException.class, () -> servico.atualizar(fantasma));
        verify(produtos, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Deve traduzir conflito de versão e violação de integridade em RepositorioException")
    void deveTraduzirFalhasDaAtualizacao() {
        Produto mouse = mouseComId(1L);
        when(produtos.existsById(1L)).thenReturn(true);
        when(produtos.saveAndFlush(mouse))
                .thenThrow(new ObjectOptimisticLockingFailureException("versão", new RuntimeException("causa")))
                .thenThrow(new DataIntegrityViolationException("duplicado"));

        RepositorioException conflito = assertThrows(RepositorioException.class, () -> servico.atualizar(mouse));
        RepositorioException integridade = assertThrows(RepositorioException.class, () -> servico.atualizar(mouse));

        assertAll(
                () -> assertTrue(conflito.getMessage().contains("alterado por outra pessoa")),
                () -> assertTrue(integridade.getMessage().contains("Falha ao gravar")));
    }

    @Test
    @DisplayName("Deve ajustar só o estoque (atualização parcial)")
    void deveAjustarEstoque() throws Exception {
        Produto mouse = mouseComId(1L);
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(produtos.saveAndFlush(mouse)).thenReturn(mouse);

        Produto ajustado = servico.ajustarEstoque(1L, 42);

        assertAll(
                () -> assertEquals(42, ajustado.getQuantidadeEmEstoque()),
                () -> assertEquals("Mouse", ajustado.getNome()));
    }

    @Test
    @DisplayName("Deve recusar ajuste de estoque negativo ou de produto inexistente")
    void deveRecusarAjusteInvalido() {
        Produto mouse = mouseComId(1L);
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(produtos.findById(2L)).thenReturn(Optional.empty());

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> servico.ajustarEstoque(1L, -1)),
                () -> assertThrows(ProdutoNaoEncontradoException.class, () -> servico.ajustarEstoque(2L, 5)),
                () -> assertEquals(10, mouse.getQuantidadeEmEstoque()));
        verify(produtos, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Soft delete: deve inativar e reativar sem apagar a linha")
    void deveInativarEReativar() throws Exception {
        Produto mouse = mouseComId(1L);
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(produtos.saveAndFlush(mouse)).thenReturn(mouse);

        assertFalse(servico.inativar(1L).isAtivo());
        assertTrue(servico.reativar(1L).isAtivo());
        verify(produtos, never()).delete(any());
    }

    @Test
    @DisplayName("Deve recusar inativar produto inexistente")
    void deveRecusarInativarInexistente() {
        when(produtos.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ProdutoNaoEncontradoException.class, () -> servico.inativar(7L));
        verify(produtos, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Deve excluir de verdade só produto que nunca foi vendido")
    void deveExcluirProdutoNuncaVendido() throws Exception {
        Produto mouse = mouseComId(1L);
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(itens.existsByProdutoId(1L)).thenReturn(false);

        servico.excluir(1L);

        verify(produtos).delete(mouse);
        verify(produtos).flush();
    }

    @Test
    @DisplayName("RESTRICT: deve recusar excluir produto que está em pedidos")
    void deveRecusarExcluirProdutoVendido() {
        Produto mouse = mouseComId(1L);
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(itens.existsByProdutoId(1L)).thenReturn(true);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> servico.excluir(1L));

        assertTrue(e.getMessage().contains("está em pedidos"));
        verify(produtos, never()).delete(any());
    }

    @Test
    @DisplayName("Deve traduzir a recusa da chave estrangeira em mensagem de negócio")
    void deveTraduzirRecusaDaChaveEstrangeira() {
        Produto mouse = mouseComId(1L);
        when(produtos.findById(1L)).thenReturn(Optional.of(mouse));
        when(itens.existsByProdutoId(1L)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("fk_item_produto")).when(produtos).flush();

        RepositorioException e = assertThrows(RepositorioException.class, () -> servico.excluir(1L));

        assertAll(
                () -> assertTrue(e.getMessage().contains("está em pedidos")),
                () -> assertFalse(e.getMessage().contains("fk_item_produto")),
                () -> assertInstanceOf(DataIntegrityViolationException.class, e.getCause()));
    }

    @Test
    @DisplayName("Deve recusar excluir produto inexistente")
    void deveRecusarExcluirInexistente() {
        when(produtos.findById(3L)).thenReturn(Optional.empty());

        assertThrows(ProdutoNaoEncontradoException.class, () -> servico.excluir(3L));
        verify(produtos, never()).delete(any());
    }
}
