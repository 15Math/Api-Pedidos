package com.pedidos.estoque.api.application.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CargaPedidoDto {

    @CsvBindByName(column = "order-id")
    private String orderId;

    @CsvBindByName(column = "cpf")
    private String cpf;

    @CsvBindByName(column = "buyer-name")
    private String buyerName;

    @CsvBindByName(column = "buyer-email")
    private String buyerEmail;

    @CsvBindByName(column = "buyer-phone-number")
    private String buyerPhoneNumber;

    // chave primaria
    @CsvBindByName(column = "sku")
    private String sku;

    @CsvBindByName(column = "product-name")
    private String productName;

    @CsvBindByName(column = "quantity-purchased")
    private BigDecimal quantityPurchased;

    @CsvBindByName(column = "item-price")
    private BigDecimal itemPrice;
}