package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;
public class Cliente extends Pessoa {

    private static int totalDeClientesCriados = 0;

    private String email;
    private String telefone;
    private Endereco endereco;

    public Cliente(String nome, String cpf, String email, String telefone) {
        super(nome, cpf);
        setEmail(email);
        setTelefone(telefone);
        totalDeClientesCriados++;
    }

    public Cliente(String nome, String cpf, String email) {
        this(nome, cpf, email, null);
    }

    public void setEmail(String email) {
        this.email = Validador.email(email);
    }

    public void setTelefone(String telefone) {
        this.telefone = Validador.telefoneOpcional(telefone);
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public static int getTotalDeClientesCriados() {
        return totalDeClientesCriados;
    }

    @Override
    public String getIdentificacao() {
        return getNome() + " (CPF " + getDocumento() + ")";
    }

    @Override
    public String toString() {
        return "Cliente{" + getIdentificacao() + ", email=" + email
                + (endereco != null ? ", endereco=" + endereco : "") + "}";
    }
}
