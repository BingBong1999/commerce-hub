package com.commercehub.inventory.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="inventory_id", nullable = false)
    private Long inventoryId;

    @Enumerated(EnumType.STRING)
    @Column(name="change_type", nullable = false)
    private InventoryChangeType changeType;

    @Column(name="quantity_delta", nullable = false)
    private Integer quantityDelta;

    private String reason;

    @Column(name="ref_id")
    private Long refId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Builder
    public InventoryHistory(Long inventoryId, InventoryChangeType changeType,
                            Integer quantityDelta, String reason, Long refId) {
        this.inventoryId = inventoryId;
        this.changeType = changeType;
        this.quantityDelta = quantityDelta;
        this.reason = reason;
        this.refId = refId;
    }
}