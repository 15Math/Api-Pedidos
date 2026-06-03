package com.pedidos.estoque.api.infrastructure.repository;

import com.pedidos.estoque.api.domain.entity.Pedido;
import com.pedidos.estoque.api.domain.entity.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, String> {
    // Busca pedidos pendentes para processamento
    List<Pedido> findByStatusOrderByValorTotalDesc(StatusPedido status);
}