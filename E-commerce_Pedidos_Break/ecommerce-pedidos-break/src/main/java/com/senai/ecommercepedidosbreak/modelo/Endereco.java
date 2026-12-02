package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Endereço de entrega. {@code @Embeddable}: não tem tabela própria; as colunas ficam dentro da
 * tabela do cliente (todas aceitam nulo, porque o endereço é opcional).
 */
@Embeddable
public class Endereco {

    @Column(name = "logradouro", length = 150)
    private String logradouro;

    @Column(name = "numero", length = 20)
    private String numero;

    @Column(name = "cidade", length = 80)
    private String cidade;

    @Column(name = "uf", length = 2)
    private String uf;

    @Column(name = "cep", length = 9)
    private String cep;

    /** Exigido pelo JPA. */
    protected Endereco() {
    }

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

    public String getNumero() {
        return numero;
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
