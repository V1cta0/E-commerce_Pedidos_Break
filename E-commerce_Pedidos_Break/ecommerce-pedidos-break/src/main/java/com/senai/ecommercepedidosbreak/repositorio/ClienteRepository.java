package com.senai.ecommercepedidosbreak.repositorio;

import com.senai.ecommercepedidosbreak.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /** O documento (CPF/CNPJ) vem da superclasse Pessoa, guardado só com dígitos. */
    Optional<Cliente> findByDocumento(String documento);

    boolean existsByDocumento(String documento);

    Optional<Cliente> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Cliente> findByNomeContainingIgnoreCase(String trecho);
}
