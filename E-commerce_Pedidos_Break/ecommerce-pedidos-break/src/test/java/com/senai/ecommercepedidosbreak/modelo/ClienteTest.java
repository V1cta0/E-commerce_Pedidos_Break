package com.senai.ecommercepedidosbreak.modelo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    @Test
    @DisplayName("Deve criar cliente válido guardando o CPF só com dígitos")
    void deveCriarClienteValido() {
        Cliente ana = new Cliente("Ana Souza", "123.456.789-00", "ana@email.com", "(16) 99999-1234");
        assertAll(
                () -> assertEquals("Ana Souza", ana.getNome()),
                () -> assertEquals("12345678900", ana.getDocumento()),
                () -> assertEquals("ana@email.com", ana.getEmail()),
                () -> assertEquals("(16) 99999-1234", ana.getTelefone()),
                () -> assertNull(ana.getEndereco()),
                () -> assertNull(ana.getId()),
                () -> assertEquals("Ana Souza (CPF 12345678900)", ana.getIdentificacao()),
                () -> assertEquals("Ana Souza (12345678900)", ana.getResumo()));
    }

    @Test
    @DisplayName("Deve aceitar CNPJ de 14 dígitos")
    void deveAceitarCnpj() {
        Cliente loja = new Cliente("Loja Ltda", "12.345.678/0001-90", "contato@loja.com");
        assertEquals("12345678000190", loja.getDocumento());
    }

    @Test
    @DisplayName("Deve tratar o telefone como opcional")
    void deveTratarTelefoneOpcional() {
        assertAll(
                () -> assertNull(new Cliente("Bia", "11122233344", "bia@email.com").getTelefone()),
                () -> assertNull(new Cliente("Bia", "11122233344", "bia@email.com", "   ").getTelefone()));
    }

    @Test
    @DisplayName("Deve rejeitar nome, e-mail, documento e telefone inválidos")
    void deveRejeitarDadosInvalidos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Cliente(" ", "12345678900", "a@b.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Cliente("Ana", "12345678900", "sem-arroba")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Cliente("Ana", "123", "a@b.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Cliente("Ana", null, "a@b.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Cliente("Ana", "12345678900", "a@b.com", "123")));
    }

    @Test
    @DisplayName("Deve permitir trocar e-mail, telefone e endereço com validação")
    void deveAlterarComValidacao() {
        Cliente ana = new Cliente("Ana", "12345678900", "ana@email.com");
        ana.setEmail("  nova@email.com ");
        ana.setTelefone("1633334444");
        Endereco casa = new Endereco("Rua A", "10", "São Carlos", "sp", "13560-000");
        ana.setEndereco(casa);
        assertAll(
                () -> assertEquals("nova@email.com", ana.getEmail()),
                () -> assertEquals("1633334444", ana.getTelefone()),
                () -> assertSame(casa, ana.getEndereco()),
                () -> assertThrows(IllegalArgumentException.class, () -> ana.setEmail("invalido")),
                () -> assertThrows(IllegalArgumentException.class, () -> ana.setNome("")),
                () -> assertThrows(IllegalArgumentException.class, () -> ana.setDocumento("1")));
    }

    @Test
    @DisplayName("Deve contar os clientes criados")
    void deveContarClientesCriados() {
        int antes = Cliente.getTotalDeClientesCriados();
        new Cliente("Contado", "12345678900", "contado@email.com");
        assertEquals(antes + 1, Cliente.getTotalDeClientesCriados());
    }

    @Test
    @DisplayName("Deve incluir o endereço no toString só quando existir")
    void deveMontarToString() {
        Cliente ana = new Cliente("Ana", "12345678900", "ana@email.com");
        assertFalse(ana.toString().contains("endereco"));
        ana.setEndereco(new Endereco("Rua A", "10", "São Carlos", "SP", null));
        assertTrue(ana.toString().contains("endereco=Rua A, 10 - São Carlos/SP"));
    }

    @Test
    @DisplayName("Deve nascer sem versão e sem data de auditoria")
    void deveNascerSemVersaoNemAuditoria() {
        Cliente ana = new Cliente("Ana", "12345678900", "ana@email.com");
        assertAll(
                () -> assertNull(ana.getVersao()),
                () -> assertNull(ana.getAtualizadoEm()));
    }
}
