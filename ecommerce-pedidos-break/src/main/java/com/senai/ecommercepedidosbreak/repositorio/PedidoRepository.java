package com.senai.ecommercepedidosbreak.repositorio;

import com.senai.ecommercepedidosbreak.modelo.Pedido;
import com.senai.ecommercepedidosbreak.modelo.SituacaoPedido;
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

    List<Pedido> findBySituacao(SituacaoPedido situacao);

    long countBySituacao(SituacaoPedido situacao);

    /**
     * JOIN FETCH traz o pedido já com os itens em uma consulta só. A coleção é preguiçosa, e ler
     * pedido.getItens() fora da transação sem isso daria LazyInitializationException (e, em laço,
     * o problema N+1). O nome do método ficaria longo demais: aqui a @Query com JPQL comunica melhor.
     */
    @Query("SELECT p FROM Pedido p LEFT JOIN FETCH p.itens WHERE p.numero = :numero")
    Optional<Pedido> buscarComItensPorNumero(@Param("numero") String numero);

    @Query("SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.itens WHERE p.cliente.id = :clienteId")
    List<Pedido> buscarComItensPorCliente(@Param("clienteId") Long clienteId);
}
