package com.commercehub.order.client;

import com.commercehub.order.dto.request.InventoryReserveRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "inventory-service", url = "${inventory-service.url}")
public interface InventoryClient {

    @GetMapping("/inventories/check")
    boolean checkStock(
            @RequestParam Long productId,
            @RequestParam Long productOptionId,
            @RequestParam Integer quantity
    );

    @GetMapping("/inventories/reserve")
    boolean reserve( List<InventoryReserveRequest> request );
}
