package com.pedidos.estoque.api.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
@Getter
@Setter
public class Produto {
    @Id
    private String sku;
    private String nome;
    private BigDecimal estoque;

    // Regra de negócio DDD: deduzir estoque
    public void deduzirEstoque(BigDecimal quantidade) {
        if (this.estoque.compareTo(quantidade) < 0) {
            throw new RuntimeException("Estoque insuficiente para o produto: " + this.sku);
        }
        this.estoque = this.estoque.subtract(quantidade);
    }
}