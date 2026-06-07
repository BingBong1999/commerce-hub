package com.commercehub.inventory.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="product_id", nullable = false)
    private Long productId;

    @Column(name="product_option_id")
    private Long productOptionId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name="reserved_qty", nullable = false)
    private Integer reservedQty;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Inventory(Long productId, Long productOptionId, Integer quantity) {
        this.productId = productId;
        this.productOptionId = productOptionId;
        this.quantity = quantity;
        this.reservedQty = 0;
    }

    public void reserve(Integer quantity) {
        this.reservedQty += quantity;
    }
}