package com.pedidos.estoque.api.infrastructure.repository;

import com.pedidos.estoque.api.domain.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, String> {
    // O JpaRepository já provê métodos como:
    // save(), findById(), existsById(), delete(), etc.
}