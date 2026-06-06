package com.commercehub.delivery.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="order_id", nullable = false)
    private Long orderId;

    private String courier;

    @Column(name="tracking_no")
    private String trackingNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @CreationTimestamp
    @Column(name="dispatched_at", nullable = false, updatable = false)
    private LocalDateTime dispatchedAt;

    @CreationTimestamp
    @Column(name="delivered_at", nullable = false, updatable = false)
    private LocalDateTime deliveredAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Delivery(Long orderId,
                    String courier,
                    String trackingNo) {
        this.orderId = orderId;
        this.courier = courier;
        this.trackingNo = trackingNo;
        this.status = DeliveryStatus.READY;
    }
}