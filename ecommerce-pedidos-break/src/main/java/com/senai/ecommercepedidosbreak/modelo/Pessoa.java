package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;

public abstract class Pessoa {

    private String nome;
    private String documento;

    protected Pessoa(String nome, String documento) {
        setNome(nome);
        setDocumento(documento);
    }

    public void setNome(String nome) {
        this.nome = Validador.textoObrigatorio(nome, "nome");
    }

    public void setDocumento(String documento) {
        this.documento = Validador.documento(documento);
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public abstract String getIdentificacao();

    public String getResumo() {
        return nome + " (" + documento + ")";
    }
}
