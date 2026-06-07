package com.commercehub.order.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryReserveRequest {

    private Long productId;
    private Long productOptionId;
    private Integer quantity;
}