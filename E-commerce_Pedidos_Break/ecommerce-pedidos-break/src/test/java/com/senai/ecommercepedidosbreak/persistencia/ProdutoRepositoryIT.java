package com.senai.ecommercepedidosbreak.persistencia;

import com.senai.ecommercepedidosbreak.modelo.Produto;
import com.senai.ecommercepedidosbreak.repositorio.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testa o repositório contra um banco de verdade (H2 em modo MySQL), com o schema.sql como fonte da verdade
 * e o Hibernate só validando. Cada teste roda dentro de uma transação que é desfeita no final.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProdutoRepositoryIT {

    @Autowired
    ProdutoRepository repositorio;
    @Autowired
    TestEntityManager em;

    private Produto novo(String codigo, String nome, String preco, int estoque) {
        return new Produto(codigo, nome, new BigDecimal(preco), estoque);
    }

    @Test
    @DisplayName("Deve gravar, receber id, versão e data de auditoria, e ler de volta igual")
    void deveGravarELer() {
        Produto salvo = repositorio.saveAndFlush(novo("NOT-001", "Notebook", "3000.00", 5));
        Long id = salvo.getId();
        em.clear();

        Produto lido = repositorio.findById(id).orElseThrow();

        assertAll(
                () -> assertNotNull(id),
                () -> assertEquals("NOT-001", lido.getCodigo()),
                () -> assertEquals("Notebook", lido.getNome()),
                () -> assertEquals(0, new BigDecimal("3000.00").compareTo(lido.getPreco())),
                () -> assertEquals(5, lido.getQuantidadeEmEstoque()),
                () -> assertTrue(lido.isAtivo()),
                () -> assertEquals(0L, lido.getVersao()),
                () -> assertNotNull(lido.getAtualizadoEm()));
    }

    @Test
    @DisplayName("Deve consultar pelo nome do método: trecho sem diferenciar maiúsculas, código e existência")
    void deveConsultarPeloNomeDoMetodo() {
        repositorio.save(novo("NOT-001", "Notebook Gamer", "5000.00", 2));
        repositorio.save(novo("MOU-001", "Mouse", "100.00", 10));
        repositorio.flush();

        assertAll(
                () -> assertEquals(1, repositorio.findByNomeContainingIgnoreCase("BOOK").size()),
                () -> assertTrue(repositorio.findByCodigo("MOU-001").isPresent()),
                () -> assertTrue(repositorio.findByNome("Mouse").isPresent()),
                () -> assertEquals(Optional.empty(), repositorio.findByNome("Inexistente")),
                () -> assertTrue(repositorio.existsByCodigo("NOT-001")),
                () -> assertFalse(repositorio.existsByNome("Teclado")));
    }

    @Test
    @DisplayName("Soft delete: findByAtivoTrue deve esconder o produto inativo sem apagá-lo")
    void deveFiltrarInativos() {
        Produto teclado = novo("TEC-001", "Teclado", "199.00", 3);
        teclado.setAtivo(false);
        repositorio.save(teclado);
        repositorio.save(novo("MOU-001", "Mouse", "100.00", 10));
        repositorio.flush();

        List<Produto> vitrine = repositorio.findByAtivoTrue();

        assertAll(
                () -> assertEquals(1, vitrine.size()),
                () -> assertEquals("Mouse", vitrine.get(0).getNome()),
                () -> assertEquals(2, repositorio.count()));
    }

    @Test
    @DisplayName("Deve paginar a listagem de ativos (LIMIT e OFFSET) ordenando pelo nome")
    void devePaginar() {
        for (int i = 1; i <= 5; i++) {
            repositorio.save(novo("COD-" + i, "Produto " + i, "10.00", i));
        }
        repositorio.flush();

        Page<Produto> pagina1 = repositorio.findByAtivoTrue(PageRequest.of(0, 2, Sort.by("nome")));
        Page<Produto> pagina3 = repositorio.findByAtivoTrue(PageRequest.of(2, 2, Sort.by("nome")));

        assertAll(
                () -> assertEquals(2, pagina1.getContent().size()),
                () -> assertEquals(5, pagina1.getTotalElements()),
                () -> assertEquals(3, pagina1.getTotalPages()),
                () -> assertEquals("Produto 1", pagina1.getContent().get(0).getNome()),
                () -> assertEquals(1, pagina3.getContent().size()),
                () -> assertEquals("Produto 5", pagina3.getContent().get(0).getNome()));
    }

    @Test
    @DisplayName("UNIQUE no banco: segunda linha de defesa contra código duplicado")
    void deveRecusarCodigoDuplicadoNoBanco() {
        repositorio.saveAndFlush(novo("NOT-001", "Notebook", "3000.00", 5));

        assertThrows(DataIntegrityViolationException.class,
                () -> repositorio.saveAndFlush(novo("NOT-001", "Outro nome", "10.00", 1)));
    }

    @Test
    @DisplayName("Deve incrementar a versão e atualizar a auditoria a cada alteração")
    void deveIncrementarVersao() {
        Produto produto = repositorio.saveAndFlush(novo("NOT-001", "Notebook", "3000.00", 5));
        produto.setPreco(new BigDecimal("2800.00"));

        Produto alterado = repositorio.saveAndFlush(produto);

        assertAll(
                () -> assertEquals(1L, alterado.getVersao()),
                () -> assertNotNull(alterado.getAtualizadoEm()),
                () -> assertEquals(0, new BigDecimal("2800.00").compareTo(alterado.getPreco())));
    }

    @Test
    @DisplayName("Concorrência otimista: a segunda gravação sobre uma versão velha deve falhar")
    void deveDetectarConflitoDeVersao() {
        Long id = repositorio.saveAndFlush(novo("NOT-001", "Notebook", "3000.00", 5)).getId();
        em.clear();

        Produto copiaDaAna = repositorio.findById(id).orElseThrow();
        em.detach(copiaDaAna);
        Produto copiaDoBruno = repositorio.findById(id).orElseThrow();
        em.detach(copiaDoBruno);

        copiaDaAna.setPreco(new BigDecimal("2900.00"));
        repositorio.saveAndFlush(copiaDaAna);          // a Ana grava primeiro: versão 0 -> 1

        copiaDoBruno.setPreco(new BigDecimal("2700.00"));
        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> repositorio.saveAndFlush(copiaDoBruno));   // o Bruno ainda tem a versão 0
    }
}
