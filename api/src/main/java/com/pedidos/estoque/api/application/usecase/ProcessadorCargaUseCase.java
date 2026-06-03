package com.pedidos.estoque.api.application.usecase;

import com.pedidos.estoque.api.application.dto.CargaPedidoDto;
import com.pedidos.estoque.api.domain.entity.*;
import com.pedidos.estoque.api.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessadorCargaUseCase {

    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemRepository;

    @Transactional
    public void processarArquivo(List<CargaPedidoDto> linhasCarga) {
        log.info("Iniciando carga de {} linhas do arquivo...", linhasCarga.size());

        Map<String, List<CargaPedidoDto>> pedidosAgrupados = linhasCarga.stream()
                .collect(Collectors.groupingBy(CargaPedidoDto::getOrderId));

        for (Map.Entry<String, List<CargaPedidoDto>> entry : pedidosAgrupados.entrySet()) {
            String orderId = entry.getKey();
            List<CargaPedidoDto> linhasDoPedido = entry.getValue();

            CargaPedidoDto dadosBase = linhasDoPedido.get(0);

            Cliente cliente = clienteRepository.findById(dadosBase.getCpf()).orElseGet(() -> {
                Cliente c = new Cliente();
                c.setCpf(dadosBase.getCpf());
                c.setNome(dadosBase.getBuyerName());
                c.setEmail(dadosBase.getBuyerEmail());
                c.setTelefone(dadosBase.getBuyerPhoneNumber());
                return clienteRepository.save(c);
            });

            //Garantir Pedido
            Pedido pedido = pedidoRepository.findById(orderId).orElseGet(() -> {
                Pedido p = new Pedido();
                p.setOrderId(orderId);
                p.setCliente(cliente);
                p.setDataCompra(LocalDateTime.now());
                p.setStatus(StatusPedido.NOVO);
                p.setValorTotal(BigDecimal.ZERO);
                return pedidoRepository.save(p);
            });

            BigDecimal valorTotalPedido = BigDecimal.ZERO;

            //Processar Itens e Produtos
            for (CargaPedidoDto linha : linhasDoPedido) {
                Produto produto = produtoRepository.findById(linha.getSku()).orElseGet(() -> {
                    Produto p = new Produto();
                    p.setSku(linha.getSku());
                    p.setNome(linha.getProductName());
                    p.setEstoque(BigDecimal.ZERO);
                    return produtoRepository.save(p);
                });

                ItemPedido item = new ItemPedido();
                item.setOrderItemId(orderId + "_" + linha.getSku());
                item.setPedido(pedido);
                item.setProduto(produto);
                item.setQuantidade(linha.getQuantityPurchased());
                item.setPrecoUnitario(linha.getItemPrice());
                itemRepository.save(item);

                BigDecimal totalItem = linha.getQuantityPurchased().multiply(linha.getItemPrice());
                valorTotalPedido = valorTotalPedido.add(totalItem);
            }
            pedido.setValorTotal(valorTotalPedido);
            pedidoRepository.save(pedido);
        }

        log.info("Carga concluída com sucesso!");
    }
}