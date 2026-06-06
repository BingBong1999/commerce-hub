package com.commercehub.payment.domain;

public enum PaymentStatus {
    READY,
    IN_PROGRESS,
    DONE,
    FAILED,
    CANCELLED,
    PARTIAL_CANCELLED
}