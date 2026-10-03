package com.senai.ecommercepedidosbreak.util;

import com.senai.ecommercepedidosbreak.excecao.Mensagens;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Validador() {
    }

    public static <T> T obrigatorio(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(String.format(Mensagens.CAMPO_OBRIGATORIO, campo));
        }
        return valor;
    }

    public static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(String.format(Mensagens.CAMPO_OBRIGATORIO, campo));
        }
        return valor.trim();
    }

    public static BigDecimal naoNegativo(BigDecimal valor, String campo) {
        obrigatorio(valor, campo);
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(String.format(Mensagens.VALOR_NEGATIVO, campo, valor));
        }
        return valor;
    }

    public static BigDecimal positivo(BigDecimal valor, String campo) {
        obrigatorio(valor, campo);
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(String.format(Mensagens.VALOR_NAO_POSITIVO, campo, valor));
        }
        return valor;
    }

    public static int inteiroPositivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(String.format(Mensagens.VALOR_NAO_POSITIVO, campo, valor));
        }
        return valor;
    }

    public static int inteiroNaoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException(String.format(Mensagens.VALOR_NEGATIVO, campo, valor));
        }
        return valor;
    }

    public static int inteiroEntre(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(
                    String.format(Mensagens.VALOR_FORA_DO_INTERVALO, campo, minimo, maximo, valor));
        }
        return valor;
    }

    public static double decimalPositivo(double valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(String.format(Mensagens.VALOR_NAO_POSITIVO, campo, valor));
        }
        return valor;
    }

    public static String email(String valor) {
        if (valor == null || !EMAIL.matcher(valor.trim()).matches()) {
            throw new IllegalArgumentException(String.format(Mensagens.EMAIL_INVALIDO, valor));
        }
        return valor.trim();
    }

    public static String documento(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(String.format(Mensagens.CAMPO_OBRIGATORIO, "documento"));
        }
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.length() != 11 && digitos.length() != 14) {
            throw new IllegalArgumentException(String.format(Mensagens.DOCUMENTO_INVALIDO, valor));
        }
        return digitos;
    }

    public static String telefoneOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.length() != 10 && digitos.length() != 11) {
            throw new IllegalArgumentException(String.format(Mensagens.TELEFONE_INVALIDO, valor));
        }
        return valor.trim();
    }

    public static String uf(String valor) {
        if (valor == null || !valor.trim().matches("[A-Za-z]{2}")) {
            throw new IllegalArgumentException(String.format(Mensagens.UF_INVALIDA, valor));
        }
        return valor.trim().toUpperCase();
    }

    public static String cepOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        if (!valor.trim().matches("\\d{5}-?\\d{3}")) {
            throw new IllegalArgumentException(String.format(Mensagens.CEP_INVALIDO, valor));
        }
        return valor.trim();
    }

    public static LocalDate dataNaoPassada(LocalDate valor, String campo) {
        obrigatorio(valor, campo);
        if (valor.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(String.format(Mensagens.DATA_NO_PASSADO, campo, valor));
        }
        return valor;
    }
}
