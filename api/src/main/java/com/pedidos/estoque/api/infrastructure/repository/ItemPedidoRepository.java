package com.pedidos.estoque.api.infrastructure.repository;

import com.pedidos.estoque.api.domain.entity.ItemPedido;
import com.pedidos.estoque.api.domain.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, String> {
    List<ItemPedido> findByPedido(Pedido pedido);
}