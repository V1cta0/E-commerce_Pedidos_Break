package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.excecao.EstoqueInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoTest {

    private Produto notebook;

    @BeforeEach
    void prepararCenario() {
        notebook = new Produto("NOT-001", "Notebook", "Notebook 14 polegadas", new BigDecimal("3000.00"), 5);
    }

    @Test
    @DisplayName("Deve criar produto válido, ativo e com os dados informados")
    void deveCriarProdutoValido() {
        assertAll(
                () -> assertEquals("NOT-001", notebook.getCodigo()),
                () -> assertEquals("Notebook", notebook.getNome()),
                () -> assertEquals("Notebook 14 polegadas", notebook.getDescricao()),
                () -> assertEquals(0, new BigDecimal("3000.00").compareTo(notebook.getPreco())),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()),
                () -> assertTrue(notebook.isAtivo()),
                () -> assertNull(notebook.getId()));
    }

    @Test
    @DisplayName("Deve usar descrição vazia no construtor curto e aparar espaços")
    void deveUsarDescricaoVaziaNoConstrutorCurto() {
        Produto mouse = new Produto("MOU-001", "  Mouse  ", new BigDecimal("89.90"), 40);
        assertAll(
                () -> assertEquals("", mouse.getDescricao()),
                () -> assertEquals("Mouse", mouse.getNome()));
        mouse.setDescricao(null);
        assertEquals("", mouse.getDescricao());
        mouse.setDescricao("  sem fio  ");
        assertEquals("sem fio", mouse.getDescricao());
    }

    @Test
    @DisplayName("Deve rejeitar código, nome, preço e estoque inválidos")
    void deveRejeitarDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Produto(" ", "Teclado", new BigDecimal("10"), 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Produto("TEC-1", "", new BigDecimal("10"), 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Produto("TEC-1", "Teclado", new BigDecimal("-0.01"), 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Produto("TEC-1", "Teclado", null, 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Produto("TEC-1", "Teclado", new BigDecimal("10"), -1)));
    }

    @Test
    @DisplayName("Deve aceitar preço zero e estoque zero (limites válidos)")
    void deveAceitarLimites() {
        Produto brinde = new Produto("BRI-1", "Brinde", BigDecimal.ZERO, 0);
        assertAll(
                () -> assertEquals(0, BigDecimal.ZERO.compareTo(brinde.getPreco())),
                () -> assertEquals(0, brinde.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve baixar o estoque quando há unidades suficientes")
    void deveBaixarEstoque() throws EstoqueInsuficienteException {
        notebook.baixarEstoque(2);
        assertEquals(3, notebook.getQuantidadeEmEstoque());
        notebook.baixarEstoque(3);
        assertEquals(0, notebook.getQuantidadeEmEstoque());
    }

    @Test
    @DisplayName("Deve lançar EstoqueInsuficienteException sem alterar o estoque")
    void deveRecusarBaixaAcimaDoEstoque() {
        EstoqueInsuficienteException e = assertThrows(EstoqueInsuficienteException.class,
                () -> notebook.baixarEstoque(6));
        assertAll(
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()),
                () -> assertEquals("Notebook", e.getProduto()),
                () -> assertEquals(6, e.getQuantidadeSolicitada()),
                () -> assertEquals(5, e.getQuantidadeDisponivel()),
                () -> assertTrue(e.getMessage().contains("restam 5")));
    }

    @Test
    @DisplayName("Deve recusar baixa de produto inativo como indisponível")
    void deveRecusarBaixaDeProdutoInativo() {
        notebook.setAtivo(false);
        EstoqueInsuficienteException e = assertThrows(EstoqueInsuficienteException.class,
                () -> notebook.baixarEstoque(1));
        assertAll(
                () -> assertEquals(0, e.getQuantidadeDisponivel()),
                () -> assertTrue(e.getMessage().contains("esgotado ou indisponível")),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve rejeitar quantidade zero ou negativa na baixa")
    void deveRejeitarQuantidadeInvalidaNaBaixa() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> notebook.baixarEstoque(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> notebook.baixarEstoque(-3)),
                () -> assertEquals(5, notebook.getQuantidadeEmEstoque()));
    }

    @Test
    @DisplayName("Deve informar estoque disponível conforme quantidade e situação")
    void deveInformarEstoqueDisponivel() {
        assertAll(
                () -> assertTrue(notebook.temEstoqueDisponivel(5)),
                () -> assertFalse(notebook.temEstoqueDisponivel(6)),
                () -> assertFalse(notebook.temEstoqueDisponivel(0)));
        notebook.setAtivo(false);
        assertFalse(notebook.temEstoqueDisponivel(1));
    }

    @Test
    @DisplayName("Deve repor estoque e rejeitar reposição inválida")
    void deveReporEstoque() {
        notebook.reporEstoque(4);
        assertEquals(9, notebook.getQuantidadeEmEstoque());
        assertThrows(IllegalArgumentException.class, () -> notebook.reporEstoque(0));
    }

    @Test
    @DisplayName("Deve permitir alterar nome, preço e quantidade respeitando as validações")
    void deveAlterarComValidacao() {
        notebook.setNome("Notebook Pro");
        notebook.setPreco(new BigDecimal("3500.00"));
        notebook.setQuantidadeEmEstoque(7);
        assertAll(
                () -> assertEquals("Notebook Pro", notebook.getNome()),
                () -> assertEquals(0, new BigDecimal("3500.00").compareTo(notebook.getPreco())),
                () -> assertEquals(7, notebook.getQuantidadeEmEstoque()),
                () -> assertThrows(IllegalArgumentException.class, () -> notebook.setNome(" ")),
                () -> assertThrows(IllegalArgumentException.class, () -> notebook.setQuantidadeEmEstoque(-1)));
    }

    @Test
    @DisplayName("Deve contar os produtos criados")
    void deveContarProdutosCriados() {
        int antes = Produto.getTotalDeProdutosCriados();
        new Produto("CNT-1", "Contado", BigDecimal.ONE, 1);
        assertEquals(antes + 1, Produto.getTotalDeProdutosCriados());
    }

    @Test
    @DisplayName("Deve montar toString com código, nome e situação")
    void deveMontarToString() {
        String texto = notebook.toString();
        assertAll(
                () -> assertTrue(texto.contains("NOT-001")),
                () -> assertTrue(texto.contains("Notebook")),
                () -> assertTrue(texto.contains("ativo=true")));
    }

    @Test
    @DisplayName("Deve nascer sem versão e sem data de auditoria (preenchidas só ao gravar)")
    void deveNascerSemVersaoNemAuditoria() {
        assertAll(
                () -> assertNull(notebook.getVersao()),
                () -> assertNull(notebook.getAtualizadoEm()));
    }
}
