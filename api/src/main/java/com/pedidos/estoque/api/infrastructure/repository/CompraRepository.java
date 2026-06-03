package com.pedidos.estoque.api.infrastructure.repository;

import com.pedidos.estoque.api.domain.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompraRepository extends JpaRepository<Compra, Long> {}