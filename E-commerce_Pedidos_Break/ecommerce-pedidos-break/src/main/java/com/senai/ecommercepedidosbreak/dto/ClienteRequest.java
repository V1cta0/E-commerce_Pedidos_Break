package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.Endereco;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Entrada do POST /clientes. */
public record ClienteRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres")
        String nome,
        @NotBlank(message = "Documento é obrigatório")
        @Size(max = 18, message = "Documento deve ser um CPF ou CNPJ")
        String documento,
        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 120, message = "E-mail deve ter no máximo 120 caracteres")
        String email,
        @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
        String telefone,
        @Valid
        EnderecoDto endereco) {

    public Endereco enderecoParaDominio() {
        return endereco == null ? null : endereco.paraDominio();
    }
}
