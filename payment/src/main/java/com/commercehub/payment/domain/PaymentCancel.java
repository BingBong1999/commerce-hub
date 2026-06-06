package com.commercehub.payment.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_cancel")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentCancel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="payment_id", nullable = false)
    private Long paymentId;

    @Column(name="cancel_amount", nullable = false)
    private BigDecimal cancelAmount;

    @Column(nullable = false)
    private String reason;

    @CreationTimestamp
    @Column(name="cancelled_at", nullable = false, updatable = false)
    private LocalDateTime cancelledAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Builder
    public PaymentCancel(Long paymentId, BigDecimal cancelAmount, String reason) {
        this.paymentId = paymentId;
        this.cancelAmount = cancelAmount;
        this.reason = reason;
    }
}