package com.commercehub.payment.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class PaymentCancelRequest {
    private BigDecimal cancelAmount;
    private String reason;
}