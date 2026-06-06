package com.commercehub.order.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class OrderItemCreateRequest {

    private Long productId;
    private Long productOptionId;

    private String productName;
    private String optionName;

    private BigDecimal unitPrice;

    private Integer quantity;

    private BigDecimal itemPrice;
}