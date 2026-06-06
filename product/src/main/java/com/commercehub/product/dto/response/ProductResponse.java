package com.commercehub.product.dto.response;

import com.commercehub.product.domain.Product;
import com.commercehub.product.domain.ProductStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductResponse {

    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private ProductStatus status;

    public static ProductResponse from(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .categoryId(product.getCategoryId())
                .name(product.getName())
                .description(product.getDescription())
                .basePrice(product.getBasePrice())
                .status(product.getStatus())
                .build();
    }
}