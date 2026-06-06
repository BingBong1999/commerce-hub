package com.commercehub.product.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class ProductOptionCreateRequest {

    private String optionName;
    private String optionValue;
    private BigDecimal extraPrice;
}