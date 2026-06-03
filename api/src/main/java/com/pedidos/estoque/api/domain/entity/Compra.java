package com.pedidos.estoque.api.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "compras")
@Getter
@Setter
public class Compra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "sku")
    private Produto produto;

    @Column(name = "quantidade_necessaria")
    private BigDecimal quantidadeNecessaria;

    @Column(name = "data_registro")
    private LocalDateTime dataRegistro = LocalDateTime.now();

    private String status = "PENDENTE";
}