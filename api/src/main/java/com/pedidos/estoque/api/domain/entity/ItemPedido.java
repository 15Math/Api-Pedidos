package com.pedidos.estoque.api.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "itens_pedido")
@Getter
@Setter
public class ItemPedido {
    @Id
    @Column(name = "order_item_id")
    private String orderItemId;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "sku")
    private Produto produto;

    private BigDecimal quantidade;

    @Column(name = "preco_unitario")
    private BigDecimal precoUnitario;
}