package com.senai.ecommercepedidosbreak.dto;

import org.springframework.validation.FieldError;

public record CampoInvalido(String campo, String mensagem) {

    public CampoInvalido(FieldError erro) {
        this(erro.getField(), erro.getDefaultMessage());
    }
}
