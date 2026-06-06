package com.commercehub.inventory.dto.request;

import com.commercehub.inventory.domain.InventoryChangeType;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class InventoryChangeRequest {

    private InventoryChangeType changeType;
    private Integer quantityDelta;
    private String reason;
    private Long refId;
}