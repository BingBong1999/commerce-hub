package com.commercehub.delivery.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_tracking")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeliveryTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="delivery_id", nullable = false)
    private Long deliveryId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    private String location;

    private String description;

    @CreationTimestamp
    @Column(name="tracked_at", nullable = false, updatable = false)
    private LocalDateTime trackedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Builder
    public DeliveryTracking(Long deliveryId,
                            DeliveryStatus status,
                            String location,
                            String description,
                            LocalDateTime trackedAt) {
        this.deliveryId = deliveryId;
        this.status = status;
        this.location = location;
        this.description = description;
        this.trackedAt = trackedAt;
    }
}