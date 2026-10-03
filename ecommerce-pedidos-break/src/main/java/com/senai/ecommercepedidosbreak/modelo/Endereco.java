package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;

public class Endereco {

    private final String logradouro;
    private final String numero;
    private final String cidade;
    private final String uf;
    private final String cep;

    public Endereco(String logradouro, String numero, String cidade, String uf, String cep) {
        this.logradouro = Validador.textoObrigatorio(logradouro, "logradouro");
        this.numero = (numero == null || numero.isBlank()) ? "S/N" : numero.trim();
        this.cidade = Validador.textoObrigatorio(cidade, "cidade");
        this.uf = Validador.uf(uf);
        this.cep = Validador.cepOpcional(cep);
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getUf() {
        return uf;
    }

    public String getCep() {
        return cep;
    }

    @Override
    public String toString() {
        return logradouro + ", " + numero + " - " + cidade + "/" + uf
                + (cep != null ? " CEP " + cep : "");
    }
}
