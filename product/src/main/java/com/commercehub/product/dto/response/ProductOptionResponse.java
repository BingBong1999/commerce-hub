package com.commercehub.product.dto.response;

import com.commercehub.product.domain.ProductOption;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductOptionResponse {

    private Long id;
    private Long productId;
    private String optionName;
    private String optionValue;
    private BigDecimal extraPrice;

    public static ProductOptionResponse from(ProductOption option) {
        return ProductOptionResponse.builder()
                .id(option.getId())
                .productId(option.getProductId())
                .optionName(option.getOptionName())
                .optionValue(option.getOptionValue())
                .extraPrice(option.getExtraPrice())
                .build();
    }
}