package com.senai.ecommercepedidosbreak.modelo.pagamento;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PixTest {

    @Test
    @DisplayName("Deve criar Pix válido e processar registrando a data do pagamento")
    void deveProcessarPix() throws Exception {
        Pix pix = new Pix(new BigDecimal("50.00"), " chave@email.com ");
        assertNull(pix.getDataDoPagamento());
        pix.processar();
        assertAll(
                () -> assertEquals("chave@email.com", pix.getChave()),
                () -> assertEquals("Pix", pix.getNomeDaForma()),
                () -> assertNotNull(pix.getDataDoPagamento()),
                () -> assertEquals(0, new BigDecimal("50.00").compareTo(pix.getValor())),
                () -> assertTrue(pix.getResumo().contains("chave chave@email.com")),
                () -> assertTrue(pix.getResumo().contains("R$ 50.00")));
    }

    @Test
    @DisplayName("Deve rejeitar valor zero, negativo ou nulo e chave em branco")
    void deveRejeitarDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.ZERO, "chave")),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(new BigDecimal("-1"), "chave")),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(null, "chave")),
                () -> assertThrows(IllegalArgumentException.class, () -> new Pix(BigDecimal.TEN, " ")));
    }

    @Test
    @DisplayName("Deve permitir trocar a chave e o valor com validação")
    void deveAlterarComValidacao() {
        Pix pix = new Pix(BigDecimal.TEN, "a@b.com");
        pix.setChave("c@d.com");
        pix.setValor(new BigDecimal("20.00"));
        assertAll(
                () -> assertEquals("c@d.com", pix.getChave()),
                () -> assertEquals(0, new BigDecimal("20.00").compareTo(pix.getValor())),
                () -> assertThrows(IllegalArgumentException.class, () -> pix.setValor(BigDecimal.ZERO)));
    }
}
