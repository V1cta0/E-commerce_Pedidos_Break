package com.senai.ecommercepedidosbreak.modelo;

import com.senai.ecommercepedidosbreak.util.Validador;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;

@Entity
@Table(name = "cliente")
public class Cliente extends Pessoa {

    private static int totalDeClientesCriados = 0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, length = 120, unique = true)
    private String email;

    @Column(name = "telefone", length = 20)
    private String telefone;

    @Embedded
    private Endereco endereco;

    /** Controle de concorrência otimista: se duas pessoas editam o mesmo cliente, a segunda falha. */
    @Version
    @Column(name = "versao", nullable = false)
    private Long versao;

    /** Auditoria: preenchida pelo sistema a cada gravação. */
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /** Exigido pelo JPA. Ninguém deve usá-lo para criar clientes de verdade. */
    protected Cliente() {
        super();
    }

    public Cliente(String nome, String cpf, String email, String telefone) {
        super(nome, cpf);
        setEmail(email);
        setTelefone(telefone);
        totalDeClientesCriados++;
    }

    public Cliente(String nome, String cpf, String email) {
        this(nome, cpf, email, null);
    }

    @PrePersist
    @PreUpdate
    void registrarAtualizacao() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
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

    public Long getVersao() {
        return versao;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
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
