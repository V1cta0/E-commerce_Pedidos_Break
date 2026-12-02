package com.senai.ecommercepedidosbreak.repositorio;

import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByNumero(String numero);

    boolean existsByNumero(String numero);

    /** WHERE cliente_id = ? */
    List<Pedido> findByClienteId(Long clienteId);

    boolean existsByClienteId(Long clienteId);

    /** O grafo traz cliente, itens e produtos de uma vez: a API monta o DTO depois que a transação acaba. */
    @EntityGraph(attributePaths = {"cliente", "itens", "itens.produto"})
    List<Pedido> findBySituacao(SituacaoPedido situacao);

    long countBySituacao(SituacaoPedido situacao);

    /**
     * JOIN FETCH traz o pedido já com os itens em uma consulta só. A coleção é preguiçosa, e ler
     * pedido.getItens() fora da transação sem isso daria LazyInitializationException (e, em laço,
     * o problema N+1). O nome do método ficaria longo demais: aqui a @Query com JPQL comunica melhor.
     */
    @Query("SELECT p FROM Pedido p JOIN FETCH p.cliente LEFT JOIN FETCH p.itens i LEFT JOIN FETCH i.produto "
            + "WHERE p.numero = :numero")
    Optional<Pedido> buscarComItensPorNumero(@Param("numero") String numero);

    @Query("SELECT DISTINCT p FROM Pedido p JOIN FETCH p.cliente LEFT JOIN FETCH p.itens i LEFT JOIN FETCH i.produto "
            + "WHERE p.cliente.id = :clienteId")
    List<Pedido> buscarComItensPorCliente(@Param("clienteId") Long clienteId);

    @Query("SELECT DISTINCT p FROM Pedido p JOIN FETCH p.cliente LEFT JOIN FETCH p.itens i LEFT JOIN FETCH i.produto "
            + "ORDER BY p.data DESC")
    List<Pedido> buscarTodosComItens();
}
