package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;

public class Funcionario extends Pessoa {

    private String matricula;
    private String cargo;

    public Funcionario(String nome, String cpf, String matricula, String cargo) {
        super(nome, cpf);
        setMatricula(matricula);
        setCargo(cargo);
    }

    public void setMatricula(String matricula) {
        this.matricula = Validador.textoObrigatorio(matricula, "matrícula");
    }

    public void setCargo(String cargo) {
        this.cargo = Validador.textoObrigatorio(cargo, "cargo");
    }

    public String getMatricula() {
        return matricula;
    }

    public String getCargo() {
        return cargo;
    }

    @Override
    public String getIdentificacao() {
        return getNome() + " - matrícula " + matricula;
    }

    @Override
    public String getResumo() {
        return super.getResumo() + " - " + cargo;
    }

    @Override
    public String toString() {
        return "Funcionario{" + getIdentificacao() + ", cargo=" + cargo + "}";
    }
}
