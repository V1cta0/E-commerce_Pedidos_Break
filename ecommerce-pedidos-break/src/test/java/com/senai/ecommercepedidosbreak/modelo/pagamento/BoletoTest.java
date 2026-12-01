package com.senai.ecommercepedidosbreak.modelo.pagamento;

import com.senai.ecommercepedidosbreak.excecao.PagamentoRecusadoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BoletoTest {

    @Test
    @DisplayName("Deve gerar boleto com código de barras e processar registrando a data")
    void deveProcessarBoleto() throws Exception {
        LocalDate vencimento = LocalDate.now().plusDays(3);
        Boleto boleto = new Boleto(new BigDecimal("80.00"), vencimento);
        boleto.processar();
        assertAll(
                () -> assertTrue(boleto.getCodigoDeBarras().startsWith("23790")),
                () -> assertEquals(vencimento, boleto.getDataDeVencimento()),
                () -> assertEquals("Boleto", boleto.getNomeDaForma()),
                () -> assertNotNull(boleto.getDataDoPagamento()),
                () -> assertTrue(boleto.getResumo().contains("vence em " + vencimento)));
    }

    @Test
    @DisplayName("Deve aceitar vencimento hoje e rejeitar data passada ou nula")
    void deveValidarVencimento() {
        assertAll(
                () -> assertEquals(LocalDate.now(),
                        new Boleto(BigDecimal.TEN, LocalDate.now()).getDataDeVencimento()),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Boleto(BigDecimal.TEN, LocalDate.now().minusDays(1))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Boleto(BigDecimal.TEN, null)));
    }

    @Test
    @DisplayName("Deve recusar o processamento se o boleto venceu entre a criação e o pagamento")
    void deveRecusarBoletoVencidoNoProcessamento() throws Exception {
        Boleto boleto = new Boleto(new BigDecimal("80.00"), LocalDate.now());
        // simula a passagem do tempo: a data é validada na criação, então só reflexão consegue "envelhecê-lo"
        Field campo = Boleto.class.getDeclaredField("dataDeVencimento");
        campo.setAccessible(true);
        campo.set(boleto, LocalDate.now().minusDays(1));

        PagamentoRecusadoException e = assertThrows(PagamentoRecusadoException.class, boleto::processar);
        assertAll(
                () -> assertEquals("Boleto", e.getFormaPagamento()),
                () -> assertTrue(e.getMotivo().contains("o boleto venceu em")),
                () -> assertNull(boleto.getDataDoPagamento()));
    }

    @Test
    @DisplayName("Deve permitir trocar o vencimento com validação")
    void deveAlterarVencimento() {
        Boleto boleto = new Boleto(BigDecimal.TEN, LocalDate.now());
        LocalDate novo = LocalDate.now().plusDays(10);
        boleto.setDataDeVencimento(novo);
        assertAll(
                () -> assertEquals(novo, boleto.getDataDeVencimento()),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> boleto.setDataDeVencimento(LocalDate.now().minusDays(2))));
    }
}
