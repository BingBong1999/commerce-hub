package com.commercehub.inventory.dto.response;

import com.commercehub.inventory.domain.Inventory;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InventoryResponse {

    private Long id;
    private Long productId;
    private Long productOptionId;
    private Integer quantity;
    private Integer reservedQty;

    public static InventoryResponse from(Inventory inventory) {
        return InventoryResponse.builder()
                .id(inventory.getId())
                .productId(inventory.getProductId())
                .productOptionId(inventory.getProductOptionId())
                .quantity(inventory.getQuantity())
                .reservedQty(inventory.getReservedQty())
                .build();
    }
}