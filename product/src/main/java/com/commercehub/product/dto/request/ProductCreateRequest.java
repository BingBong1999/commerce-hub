package com.commercehub.product.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class ProductCreateRequest {

    private Long categoryId;
    private String name;
    private String description;
    private BigDecimal basePrice;
}