package com.commercehub.product.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_option")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="product_id", nullable = false)
    private Long productId;

    @Column(name="option_name", nullable = false)
    private String optionName;

    @Column(name="option_value", nullable = false)
    private String optionValue;

    @Column(name="extra_price", nullable = false)
    private BigDecimal extraPrice;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Builder
    public ProductOption(Long productId,
                         String optionName,
                         String optionValue,
                         BigDecimal extraPrice) {
        this.productId = productId;
        this.optionName = optionName;
        this.optionValue = optionValue;
        this.extraPrice = extraPrice;
    }
}