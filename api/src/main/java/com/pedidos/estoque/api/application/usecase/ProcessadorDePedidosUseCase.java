package com.pedidos.estoque.api.application.usecase;

import com.pedidos.estoque.api.domain.entity.*;
import com.pedidos.estoque.api.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessadorDePedidosUseCase {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final CompraRepository compraRepository;

    @Transactional
    public void processarPedidosNovos() {
        log.info("--- INICIANDO REGRA DE NEGÓCIO (ESTOQUE) ---");

        List<Pedido> pedidos = pedidoRepository.findByStatusOrderByValorTotalDesc(StatusPedido.NOVO);

        for (Pedido pedido : pedidos) {
            if (podeAtenderPedido(pedido)) {
                processarPedidoComSucesso(pedido);
            } else {
                registrarPendenciaCompra(pedido);
            }
        }

        log.info("--- PROCESSAMENTO CONCLUÍDO ---");
    }

    private boolean podeAtenderPedido(Pedido pedido) {
        return pedido.getItens().stream().allMatch(item ->
                item.getProduto().getEstoque().compareTo(item.getQuantidade()) >= 0
        );
    }

    private void processarPedidoComSucesso(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();
            BigDecimal saldoAnterior = produto.getEstoque();

            // Deduz estoque via regra de negócio da entidade
            produto.deduzirEstoque(item.getQuantidade());
            produtoRepository.save(produto);

            // Grava histórico de movimentação
            MovimentacaoEstoque mov = new MovimentacaoEstoque();
            mov.setProduto(produto);
            mov.setPedido(pedido);
            mov.setQuantidadeDebitada(item.getQuantidade());
            mov.setSaldoAnterior(saldoAnterior);
            mov.setSaldoAtual(produto.getEstoque());
            mov.setDataMovimento(LocalDateTime.now());
            movimentacaoRepository.save(mov);
        }
        pedido.setStatus(StatusPedido.PROCESSADO);
        pedidoRepository.save(pedido);

        log.info("Pedido {} (R$ {}): PROCESSADO.", pedido.getOrderId(), pedido.getValorTotal());
    }

    private void registrarPendenciaCompra(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();
            if (produto.getEstoque().compareTo(item.getQuantidade()) < 0) {
                BigDecimal falta = item.getQuantidade().subtract(produto.getEstoque());

                Compra compra = new Compra();
                compra.setPedido(pedido);
                compra.setProduto(produto);
                compra.setQuantidadeNecessaria(falta);
                compra.setStatus("PENDENTE");
                compraRepository.save(compra);
            }
        }
        pedido.setStatus(StatusPedido.PENDENTE_COMPRA);
        pedidoRepository.save(pedido);

        log.info("Pedido {} (R$ {}): PENDENTE_COMPRA.", pedido.getOrderId(), pedido.getValorTotal());
    }
}