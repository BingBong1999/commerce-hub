package com.commercehub.order.dto.response;

import com.commercehub.order.domain.OrderItem;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class OrderItemResponse {

    private Long id;
    private Long orderId;

    private Long productId;
    private Long productOptionId;

    private String productName;
    private String optionName;

    private BigDecimal unitPrice;

    private Integer quantity;

    private BigDecimal itemPrice;

    public static OrderItemResponse from(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .orderId(item.getOrderId())
                .productId(item.getProductId())
                .productOptionId(item.getProductOptionId())
                .productName(item.getProductName())
                .optionName(item.getOptionName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .itemPrice(item.getItemPrice())
                .build();
    }
}