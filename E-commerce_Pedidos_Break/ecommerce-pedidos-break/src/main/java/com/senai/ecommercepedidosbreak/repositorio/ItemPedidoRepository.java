package com.senai.ecommercepedidosbreak.repositorio;

import com.senai.ecommercepedidosbreak.modelo.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    List<ItemPedido> findByPedidoId(Long pedidoId);

    /** Pergunta da política de exclusão: este produto já foi vendido? Se sim, só inativa. */
    boolean existsByProdutoId(Long produtoId);

    long countByProdutoId(Long produtoId);
}
