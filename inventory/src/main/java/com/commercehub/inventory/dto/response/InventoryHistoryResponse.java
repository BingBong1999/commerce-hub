package com.commercehub.inventory.dto.response;

import com.commercehub.inventory.domain.InventoryChangeType;
import com.commercehub.inventory.domain.InventoryHistory;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InventoryHistoryResponse {

    private Long id;
    private Long inventoryId;
    private InventoryChangeType changeType;
    private Integer quantityDelta;
    private String reason;
    private Long refId;

    public static InventoryHistoryResponse from(InventoryHistory history) {
        return InventoryHistoryResponse.builder()
                .id(history.getId())
                .inventoryId(history.getInventoryId())
                .changeType(history.getChangeType())
                .quantityDelta(history.getQuantityDelta())
                .reason(history.getReason())
                .refId(history.getRefId())
                .build();
    }
}