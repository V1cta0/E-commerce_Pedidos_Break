package com.senai.ecommercepedidosbreak.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

/** Corpo de erro único da API inteira. "campos" só aparece quando há campos inválidos (400). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(int status, String erro, String mensagem, String caminho,
                           LocalDateTime instante, List<CampoInvalido> campos) {

    /** Atalho para os erros sem lista de campos (404, 409...). */
    public ErroResponse(int status, String erro, String mensagem, String caminho) {
        this(status, erro, mensagem, caminho, LocalDateTime.now(), null);
    }
}
