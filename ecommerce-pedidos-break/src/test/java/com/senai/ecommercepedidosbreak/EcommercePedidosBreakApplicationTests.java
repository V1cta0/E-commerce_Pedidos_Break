package com.senai.ecommercepedidosbreak;

import com.senai.ecommercepedidosbreak.servico.ClienteServico;
import com.senai.ecommercepedidosbreak.servico.PedidoServico;
import com.senai.ecommercepedidosbreak.servico.ProdutoServico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Teste de fumaça: o container sobe, o Hibernate valida o schema.sql e os beans das camadas são criados. */
@SpringBootTest
class EcommercePedidosBreakApplicationTests {

    @Autowired
    ClienteServico clientes;
    @Autowired
    ProdutoServico produtos;
    @Autowired
    PedidoServico pedidos;

    @Test
    @DisplayName("Deve subir o contexto e injetar os serviços de cada camada")
    void contextLoads() {
        assertNotNull(clientes);
        assertNotNull(produtos);
        assertNotNull(pedidos);
    }
}
