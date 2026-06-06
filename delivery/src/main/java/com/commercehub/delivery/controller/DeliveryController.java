package com.commercehub.delivery.controller;

import com.commercehub.delivery.dto.request.DeliveryCreateRequest;
import com.commercehub.delivery.dto.request.DeliveryTrackingCreateRequest;
import com.commercehub.delivery.dto.response.DeliveryResponse;
import com.commercehub.delivery.dto.response.DeliveryTrackingResponse;
import com.commercehub.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping("/deliveries")
    public DeliveryResponse createDelivery(@RequestBody DeliveryCreateRequest request) {
        return deliveryService.createDelivery(request);
    }

    @GetMapping("/deliveries/{deliveryId}")
    public DeliveryResponse getDelivery(@PathVariable Long deliveryId) {
        return deliveryService.getDelivery(deliveryId);
    }

    @PostMapping("/deliveries/{deliveryId}/trackings")
    public DeliveryTrackingResponse createTracking(
            @PathVariable Long deliveryId,
            @RequestBody DeliveryTrackingCreateRequest request
    ) {
        return deliveryService.createTracking(deliveryId, request);
    }

    @GetMapping("/deliveries/{deliveryId}/trackings")
    public List<DeliveryTrackingResponse> getTrackings(@PathVariable Long deliveryId) {
        return deliveryService.getTrackings(deliveryId);
    }
}