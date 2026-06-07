package com.commercehub.inventory.service;

import com.commercehub.inventory.domain.Inventory;
import com.commercehub.inventory.domain.InventoryHistory;
import com.commercehub.inventory.dto.request.InventoryChangeRequest;
import com.commercehub.inventory.dto.request.InventoryCreateRequest;
import com.commercehub.inventory.dto.request.InventoryReserveRequest;
import com.commercehub.inventory.dto.response.InventoryHistoryResponse;
import com.commercehub.inventory.dto.response.InventoryResponse;
import com.commercehub.inventory.repository.InventoryHistoryRepository;
import com.commercehub.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;

    public InventoryResponse createInventory(InventoryCreateRequest request) {
        Inventory inventory = Inventory.builder()
                .productId(request.getProductId())
                .productOptionId(request.getProductOptionId())
                .quantity(request.getQuantity())
                .build();

        return InventoryResponse.from(inventoryRepository.save(inventory));
    }

    public InventoryResponse getInventory(Long inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new IllegalArgumentException("재고를 찾을 수 없습니다."));

        return InventoryResponse.from(inventory);
    }

    public boolean check(Long productId, Long productOptionId, Integer quantity) {

        Inventory inventory = inventoryRepository.findByProductIdAndProductOptionId(productId, productOptionId).orElseThrow(() -> new IllegalArgumentException("재고 없음"));

        int availableQuantity = inventory.getQuantity() - inventory.getReservedQty();

        return availableQuantity >= quantity;

    }

    @Transactional
    public boolean reserve(List<InventoryReserveRequest> request) {

        for ( InventoryReserveRequest requestItem : request ) {
            Inventory inventory = inventoryRepository
                    .findByProductIdAndProductOptionId(
                            requestItem.getProductId(),
                            requestItem.getProductOptionId()
                    )
                    .orElseThrow(() -> new IllegalArgumentException("재고가 부족합니다"));

            int availableQuantity = inventory.getQuantity() - inventory.getReservedQty();

            if (availableQuantity < requestItem.getQuantity()) {
                return false;
            }

            inventory.reserve(requestItem.getQuantity());

            inventoryRepository.save(inventory);
        }

        return true;
    }

    public InventoryHistoryResponse createHistory(Long inventoryId, InventoryChangeRequest request) {
        InventoryHistory history = InventoryHistory.builder()
                .inventoryId(inventoryId)
                .changeType(request.getChangeType())
                .quantityDelta(request.getQuantityDelta())
                .reason(request.getReason())
                .refId(request.getRefId())
                .build();

        return InventoryHistoryResponse.from(inventoryHistoryRepository.save(history));
    }

    public List<InventoryHistoryResponse> getHistories(Long inventoryId) {
        return inventoryHistoryRepository.findByInventoryId(inventoryId)
                .stream()
                .map(InventoryHistoryResponse::from)
                .toList();
    }
}