package com.commercehub.payment.dto.response;

import com.commercehub.payment.domain.PaymentCancel;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class PaymentCancelResponse {

    private Long id;
    private Long paymentId;
    private BigDecimal cancelAmount;
    private String reason;

    public static PaymentCancelResponse from(PaymentCancel cancel) {
        return PaymentCancelResponse.builder()
                .id(cancel.getId())
                .paymentId(cancel.getPaymentId())
                .cancelAmount(cancel.getCancelAmount())
                .reason(cancel.getReason())
                .build();
    }
}