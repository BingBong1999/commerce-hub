package com.commercehub.payment.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="order_id", nullable = false)
    private Long orderId;

    @Column(name="payment_key")
    private String paymentKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private BigDecimal amount;

    @CreationTimestamp
    @Column(name="approved_at", nullable = false, updatable = false)
    private LocalDateTime approvedAt;

    @Column(name="failed_reason")
    private String failedReason;

    @Column(name="raw_response", columnDefinition = "json")
    private String rawResponse;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Builder
    public Payment(Long orderId, String paymentKey, PaymentMethod method, BigDecimal amount) {
        this.orderId = orderId;
        this.paymentKey = paymentKey;
        this.method = method;
        this.amount = amount;
        this.status = PaymentStatus.READY;
    }
}