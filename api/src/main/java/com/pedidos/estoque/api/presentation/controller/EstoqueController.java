package com.pedidos.estoque.api.presentation.controller;

import com.pedidos.estoque.api.application.usecase.ProcessadorDePedidosUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estoque")
@RequiredArgsConstructor
public class EstoqueController {

    private final ProcessadorDePedidosUseCase processadorUseCase;

    @PostMapping("/processar")
    public ResponseEntity<String> processarPedidos() {
        processadorUseCase.processarPedidosNovos();
        return ResponseEntity.ok("Processamento de estoque concluído com sucesso!");
    }
}