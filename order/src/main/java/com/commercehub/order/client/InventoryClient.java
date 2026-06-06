package com.commercehub.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "inventory-service", url = "http://localhost:8083")
public interface InventoryClient {

    @GetMapping("/inventories/check")
    boolean checkStock(
            @RequestParam Long productId,
            @RequestParam Long productOptionId,
            @RequestParam Integer quantity
    );
}