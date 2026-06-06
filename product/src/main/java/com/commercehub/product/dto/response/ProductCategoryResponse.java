package com.commercehub.product.dto.response;

import com.commercehub.product.domain.ProductCategory;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductCategoryResponse {

    private Long id;
    private Long parentId;
    private String name;
    private Integer sortOrder;

    public static ProductCategoryResponse from(ProductCategory category) {
        return ProductCategoryResponse.builder()
                .id(category.getId())
                .parentId(category.getParentId())
                .name(category.getName())
                .sortOrder(category.getSortOrder())
                .build();
    }
}