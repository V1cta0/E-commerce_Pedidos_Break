package com.senai.ecommercepedidosbreak.repositorio;

import com.senai.ecommercepedidosbreak.modelo.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Uma interface, nenhuma implementação: o Spring Data lê o nome de cada método, traduz para SQL e gera
 * a implementação em tempo de execução. save, findById, findAll, deleteById, count e existsById vêm de graça.
 */
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /** WHERE UPPER(nome) LIKE UPPER('%trecho%') */
    List<Produto> findByNomeContainingIgnoreCase(String trecho);

    /** Filtro do soft delete: a vitrine só mostra produto ativo. */
    List<Produto> findByAtivoTrue();

    /** Mesma consulta, paginada (LIMIT e OFFSET): para listagens grandes. */
    Page<Produto> findByAtivoTrue(Pageable paginacao);

    Optional<Produto> findByNome(String nome);

    Optional<Produto> findByCodigo(String codigo);

    boolean existsByNome(String nome);

    boolean existsByCodigo(String codigo);
}
