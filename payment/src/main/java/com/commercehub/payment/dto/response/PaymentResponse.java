package com.commercehub.payment.dto.response;

import com.commercehub.payment.domain.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class PaymentResponse {

    private Long id;
    private Long orderId;
    private String paymentKey;
    private PaymentMethod method;
    private PaymentStatus status;
    private BigDecimal amount;
    private String failedReason;

    public static PaymentResponse from(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .paymentKey(payment.getPaymentKey())
                .method(payment.getMethod())
                .status(payment.getStatus())
                .amount(payment.getAmount())
                .failedReason(payment.getFailedReason())
                .build();
    }
}