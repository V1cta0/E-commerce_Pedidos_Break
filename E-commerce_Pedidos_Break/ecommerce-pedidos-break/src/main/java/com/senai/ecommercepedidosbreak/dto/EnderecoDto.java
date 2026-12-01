package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.Endereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Endereço de entrega do cliente (opcional no cadastro). Serve para entrada e saída. */
public record EnderecoDto(
        @NotBlank(message = "Logradouro é obrigatório")
        @Size(max = 150, message = "Logradouro deve ter no máximo 150 caracteres")
        String logradouro,
        @Size(max = 20, message = "Número deve ter no máximo 20 caracteres")
        String numero,
        @NotBlank(message = "Cidade é obrigatória")
        @Size(max = 80, message = "Cidade deve ter no máximo 80 caracteres")
        String cidade,
        @NotBlank(message = "UF é obrigatória")
        @Size(min = 2, max = 2, message = "UF deve ter 2 letras, como SP")
        String uf,
        @Size(max = 9, message = "CEP deve ter no máximo 9 caracteres")
        String cep) {

    public Endereco paraDominio() {
        return new Endereco(logradouro, numero, cidade, uf, cep);
    }

    public static EnderecoDto de(Endereco e) {
        return e == null ? null : new EnderecoDto(e.getLogradouro(), e.getNumero(), e.getCidade(), e.getUf(), e.getCep());
    }
}
