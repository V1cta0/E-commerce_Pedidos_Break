package com.senai.ecommercepedidosbreak.dto;

import com.senai.ecommercepedidosbreak.modelo.Cliente;

public record ClienteResponse(Long id, String nome, String documento, String email,
                              String telefone, EnderecoDto endereco) {

    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNome(), c.getDocumento(), c.getEmail(),
                c.getTelefone(), EnderecoDto.de(c.getEndereco()));
    }
}
