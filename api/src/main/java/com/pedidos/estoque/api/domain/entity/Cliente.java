package com.pedidos.estoque.api.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {
    @Id
    private String cpf;
    private String nome;
    private String email;
    private String telefone;
}