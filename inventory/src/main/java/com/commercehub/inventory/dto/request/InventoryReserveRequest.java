package com.commercehub.inventory.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class InventoryReserveRequest {

    private Long productId;
    private Long productOptionId;
    private Integer quantity;
}