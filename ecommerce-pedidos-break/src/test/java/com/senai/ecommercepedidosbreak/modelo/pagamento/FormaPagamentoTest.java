package com.senai.ecommercepedidosbreak.modelo.pagamento;

import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Testa o comportamento herdado de FormaPagamento com uma subclasse mínima, só para o teste. */
class FormaPagamentoTest {

    static class Dinheiro extends FormaPagamento {

        Dinheiro(BigDecimal valor) {
            super(valor);
        }

        @Override
        public void processar() throws PagamentoRecusadoException {
            marcarComoProcessado();
        }
    }

    @Test
    @DisplayName("Deve usar o nome da classe como nome da forma e resumir o valor")
    void deveUsarNomeDaClasseComoPadrao() throws Exception {
        Dinheiro dinheiro = new Dinheiro(new BigDecimal("25.50"));
        assertNull(dinheiro.getDataDoPagamento());
        dinheiro.processar();
        assertAll(
                () -> assertEquals("Dinheiro", dinheiro.getNomeDaForma()),
                () -> assertEquals("Dinheiro no valor de R$ 25.50", dinheiro.getResumo()),
                () -> assertNotNull(dinheiro.getDataDoPagamento()));
    }

    @Test
    @DisplayName("Deve rejeitar valor que não seja positivo")
    void deveRejeitarValorNaoPositivo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Dinheiro(BigDecimal.ZERO)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Dinheiro(null)));
    }
}
