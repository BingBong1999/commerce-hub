package com.commercehub.order.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@NoArgsConstructor
public class OrderCreateRequest {

    private Long userId;
    private String orderNo;

    private BigDecimal totalPrice;
    private BigDecimal discountPrice;
    private BigDecimal finalPrice;

    private String receiverName;
    private String receiverPhone;
    private String zipcode;
    private String address1;
    private String address2;
    private String memo;

    private List<OrderItemCreateRequest> items;
}