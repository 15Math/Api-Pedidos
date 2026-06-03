package com.pedidos.estoque.api.infrastructure.repository;

import com.pedidos.estoque.api.domain.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {}