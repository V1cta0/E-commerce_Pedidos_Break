package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * Superclasse abstrata de quem se relaciona com a loja.
 * {@code @MappedSuperclass}: não vira tabela, mas as colunas dela entram nas tabelas das subclasses
 * que forem entidades (hoje, {@link Cliente}).
 */
@MappedSuperclass
public abstract class Pessoa {

    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    @Column(name = "documento", nullable = false, length = 14)
    private String documento;

    /** Exigido pelo JPA. Ninguém deve usá-lo para criar pessoas de verdade. */
    protected Pessoa() {
    }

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
