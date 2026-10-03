package com.senai.ecommercepedidosbreak.servico;

import com.senai.ecommercepedidosbreak.excecao.ClienteNaoEncontradoException;
import com.senai.ecommercepedidosbreak.excecao.Mensagens;
import com.senai.ecommercepedidosbreak.modelo.Cliente;
import com.senai.ecommercepedidosbreak.util.Validador;

import java.util.LinkedHashMap;
import java.util.Map;

public class ClienteServico {

    private final Map<String, Cliente> clientesPorDocumento = new LinkedHashMap<>();

    public Cliente cadastrar(String nome, String documento, String email, String telefone) {
        String chave = Validador.documento(documento);
        if (clientesPorDocumento.containsKey(chave)) {
            throw new IllegalArgumentException(String.format(Mensagens.CLIENTE_DUPLICADO, documento));
        }
        Cliente cliente = new Cliente(nome, chave, email, telefone);
        clientesPorDocumento.put(chave, cliente);
        return cliente;
    }

    public Cliente buscarPorDocumento(String documento) throws ClienteNaoEncontradoException {
        String chave = Validador.documento(documento);
        Cliente cliente = clientesPorDocumento.get(chave);
        if (cliente == null) {
            throw new ClienteNaoEncontradoException(documento);
        }
        return cliente;
    }
}
