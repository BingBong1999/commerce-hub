package com.commercehub.order.dto.response;

import com.commercehub.order.domain.Order;
import com.commercehub.order.domain.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class OrderResponse {

    private Long id;
    private Long userId;
    private String orderNo;

    private OrderStatus status;

    private BigDecimal totalPrice;
    private BigDecimal discountPrice;
    private BigDecimal finalPrice;

    private String receiverName;
    private String receiverPhone;
    private String zipcode;
    private String address1;
    private String address2;
    private String memo;

    public static OrderResponse from(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .orderNo(order.getOrderNo())
                .status(order.getStatus())
                .totalPrice(order.getTotalPrice())
                .discountPrice(order.getDiscountPrice())
                .finalPrice(order.getFinalPrice())
                .receiverName(order.getReceiverName())
                .receiverPhone(order.getReceiverPhone())
                .zipcode(order.getZipcode())
                .address1(order.getAddress1())
                .address2(order.getAddress2())
                .memo(order.getMemo())
                .build();
    }
}