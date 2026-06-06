package com.commercehub.payment.dto.request;

import com.commercehub.payment.domain.PaymentMethod;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class PaymentCreateRequest {
    private Long orderId;
    private String paymentKey;
    private PaymentMethod method;
    private BigDecimal amount;
}