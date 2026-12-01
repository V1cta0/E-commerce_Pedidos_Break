package com.senai.ecommercepedidosbreak.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorTest {

    @Test
    @DisplayName("obrigatorio e textoObrigatorio devem recusar nulo e texto em branco")
    void deveValidarObrigatorios() {
        assertAll(
                () -> assertEquals("x", Validador.obrigatorio("x", "campo")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.obrigatorio(null, "campo")),
                () -> assertEquals("abc", Validador.textoObrigatorio("  abc ", "campo")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.textoObrigatorio("  ", "campo")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.textoObrigatorio(null, "campo")));
    }

    @Test
    @DisplayName("A mensagem de erro deve citar o campo")
    void deveCitarOCampoNaMensagem() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validador.textoObrigatorio("", "nome"));
        assertTrue(e.getMessage().contains("'nome'"));
    }

    @Test
    @DisplayName("Valores decimais: naoNegativo aceita zero, positivo não")
    void deveValidarDecimais() {
        assertAll(
                () -> assertEquals(BigDecimal.ZERO, Validador.naoNegativo(BigDecimal.ZERO, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.naoNegativo(new BigDecimal("-1"), "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.naoNegativo(null, "v")),
                () -> assertEquals(BigDecimal.ONE, Validador.positivo(BigDecimal.ONE, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.positivo(BigDecimal.ZERO, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.positivo(null, "v")),
                () -> assertEquals(1.5, Validador.decimalPositivo(1.5, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.decimalPositivo(0, "v")));
    }

    @Test
    @DisplayName("Valores inteiros: positivo, não negativo e intervalo")
    void deveValidarInteiros() {
        assertAll(
                () -> assertEquals(1, Validador.inteiroPositivo(1, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.inteiroPositivo(0, "v")),
                () -> assertEquals(0, Validador.inteiroNaoNegativo(0, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.inteiroNaoNegativo(-1, "v")),
                () -> assertEquals(1, Validador.inteiroEntre(1, 1, 12, "v")),
                () -> assertEquals(12, Validador.inteiroEntre(12, 1, 12, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.inteiroEntre(0, 1, 12, "v")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.inteiroEntre(13, 1, 12, "v")));
    }

    @Test
    @DisplayName("email deve seguir nome@dominio.ext")
    void deveValidarEmail() {
        assertAll(
                () -> assertEquals("a@b.com", Validador.email(" a@b.com ")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.email("a@b")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.email("a b@c.com")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.email(null)));
    }

    @Test
    @DisplayName("documento deve ter 11 (CPF) ou 14 (CNPJ) dígitos e voltar sem pontuação")
    void deveValidarDocumento() {
        assertAll(
                () -> assertEquals("12345678900", Validador.documento("123.456.789-00")),
                () -> assertEquals("12345678000190", Validador.documento("12.345.678/0001-90")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.documento("123456789")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.documento("abc")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.documento(" ")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.documento(null)));
    }

    @Test
    @DisplayName("telefoneOpcional aceita nulo/branco e 10 ou 11 dígitos")
    void deveValidarTelefone() {
        assertAll(
                () -> assertNull(Validador.telefoneOpcional(null)),
                () -> assertNull(Validador.telefoneOpcional(" ")),
                () -> assertEquals("(16) 99999-1234", Validador.telefoneOpcional(" (16) 99999-1234 ")),
                () -> assertEquals("1633334444", Validador.telefoneOpcional("1633334444")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.telefoneOpcional("12345")));
    }

    @Test
    @DisplayName("uf deve ter 2 letras e voltar em maiúsculas")
    void deveValidarUf() {
        assertAll(
                () -> assertEquals("SP", Validador.uf(" sp ")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.uf("S1")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.uf("SPP")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.uf(null)));
    }

    @Test
    @DisplayName("cepOpcional aceita nulo/branco e 8 dígitos com ou sem hífen")
    void deveValidarCep() {
        assertAll(
                () -> assertNull(Validador.cepOpcional(null)),
                () -> assertNull(Validador.cepOpcional("")),
                () -> assertEquals("76900-000", Validador.cepOpcional("76900-000")),
                () -> assertEquals("76900000", Validador.cepOpcional("76900000")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.cepOpcional("123")));
    }

    @Test
    @DisplayName("dataNaoPassada aceita hoje e rejeita ontem e nulo")
    void deveValidarData() {
        LocalDate hoje = LocalDate.now();
        assertAll(
                () -> assertEquals(hoje, Validador.dataNaoPassada(hoje, "d")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> Validador.dataNaoPassada(hoje.minusDays(1), "d")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validador.dataNaoPassada(null, "d")));
    }
}
