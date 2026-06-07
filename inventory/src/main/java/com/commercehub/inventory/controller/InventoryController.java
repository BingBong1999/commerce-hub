package com.commercehub.inventory.controller;

import com.commercehub.inventory.dto.request.InventoryChangeRequest;
import com.commercehub.inventory.dto.request.InventoryCreateRequest;
import com.commercehub.inventory.dto.request.InventoryReserveRequest;
import com.commercehub.inventory.dto.response.InventoryHistoryResponse;
import com.commercehub.inventory.dto.response.InventoryResponse;
import com.commercehub.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/inventories")
    public InventoryResponse createInventory(@RequestBody InventoryCreateRequest request) {
        return inventoryService.createInventory(request);
    }

    @GetMapping("/inventories/{inventoryId}")
    public InventoryResponse getInventory(@PathVariable Long inventoryId) {
        return inventoryService.getInventory(inventoryId);
    }

    @GetMapping("/inventories/check")
    public boolean check(@RequestParam Long productId, @RequestParam Long productOptionId, @RequestParam Integer quantity) {
        return inventoryService.check(productId, productOptionId, quantity);
    }

    @PostMapping("/inventories/reserve")
    public boolean reserve( @RequestBody List<InventoryReserveRequest> request ) {
        return inventoryService.reserve(request);
    }

    @PostMapping("/inventories/{inventoryId}/histories")
    public InventoryHistoryResponse createHistory(
            @PathVariable Long inventoryId,
            @RequestBody InventoryChangeRequest request
    ) {
        return inventoryService.createHistory(inventoryId, request);
    }

    @GetMapping("/inventories/{inventoryId}/histories")
    public List<InventoryHistoryResponse> getHistories(@PathVariable Long inventoryId) {
        return inventoryService.getHistories(inventoryId);
    }
}