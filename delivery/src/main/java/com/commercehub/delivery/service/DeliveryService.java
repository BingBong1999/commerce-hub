package com.commercehub.delivery.service;

import com.commercehub.delivery.domain.Delivery;
import com.commercehub.delivery.domain.DeliveryTracking;
import com.commercehub.delivery.dto.request.DeliveryCreateRequest;
import com.commercehub.delivery.dto.request.DeliveryTrackingCreateRequest;
import com.commercehub.delivery.dto.response.DeliveryResponse;
import com.commercehub.delivery.dto.response.DeliveryTrackingResponse;
import com.commercehub.delivery.repository.DeliveryRepository;
import com.commercehub.delivery.repository.DeliveryTrackingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DeliveryTrackingRepository deliveryTrackingRepository;

    public DeliveryResponse createDelivery(DeliveryCreateRequest request) {
        Delivery delivery = Delivery.builder()
                .orderId(request.getOrderId())
                .courier(request.getCourier())
                .trackingNo(request.getTrackingNo())
                .build();

        return DeliveryResponse.from(deliveryRepository.save(delivery));
    }

    public DeliveryResponse getDelivery(Long deliveryId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("배송을 찾을 수 없습니다."));

        return DeliveryResponse.from(delivery);
    }

    public DeliveryTrackingResponse createTracking(
            Long deliveryId,
            DeliveryTrackingCreateRequest request
    ) {
        DeliveryTracking tracking = DeliveryTracking.builder()
                .deliveryId(deliveryId)
                .status(request.getStatus())
                .location(request.getLocation())
                .description(request.getDescription())
                .trackedAt(request.getTrackedAt())
                .build();

        return DeliveryTrackingResponse.from(deliveryTrackingRepository.save(tracking));
    }

    public List<DeliveryTrackingResponse> getTrackings(Long deliveryId) {
        return deliveryTrackingRepository.findByDeliveryId(deliveryId)
                .stream()
                .map(DeliveryTrackingResponse::from)
                .toList();
    }
}