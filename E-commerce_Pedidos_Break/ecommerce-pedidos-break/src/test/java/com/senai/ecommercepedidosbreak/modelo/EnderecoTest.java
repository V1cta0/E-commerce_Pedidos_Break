package com.senai.ecommercepedidosbreak.modelo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnderecoTest {

    @Test
    @DisplayName("Deve criar endereço válido normalizando a UF")
    void deveCriarEnderecoValido() {
        Endereco e = new Endereco("Rua das Flores", "123", "Ji-Paraná", "ro", "76900-000");
        assertAll(
                () -> assertEquals("Rua das Flores", e.getLogradouro()),
                () -> assertEquals("123", e.getNumero()),
                () -> assertEquals("Ji-Paraná", e.getCidade()),
                () -> assertEquals("RO", e.getUf()),
                () -> assertEquals("76900-000", e.getCep()),
                () -> assertEquals("Rua das Flores, 123 - Ji-Paraná/RO CEP 76900-000", e.toString()));
    }

    @Test
    @DisplayName("Deve usar S/N quando o número não for informado e aceitar CEP ausente")
    void deveUsarSemNumeroECepOpcional() {
        Endereco e = new Endereco("Rua B", " ", "Cidade", "SP", null);
        assertAll(
                () -> assertEquals("S/N", e.getNumero()),
                () -> assertNull(e.getCep()),
                () -> assertEquals("Rua B, S/N - Cidade/SP", e.toString()),
                () -> assertEquals("S/N", new Endereco("Rua B", null, "Cidade", "SP", "").getNumero()));
    }

    @Test
    @DisplayName("Deve rejeitar logradouro, cidade, UF e CEP inválidos")
    void deveRejeitarDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Endereco("", "1", "Cidade", "SP", null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Endereco("Rua", "1", " ", "SP", null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Endereco("Rua", "1", "Cidade", "SPP", null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Endereco("Rua", "1", "Cidade", null, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Endereco("Rua", "1", "Cidade", "SP", "123")));
    }
}
