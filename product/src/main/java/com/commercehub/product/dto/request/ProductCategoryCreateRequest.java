package com.commercehub.product.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ProductCategoryCreateRequest {

    private Long parentId;
    private String name;
    private Integer sortOrder;
}