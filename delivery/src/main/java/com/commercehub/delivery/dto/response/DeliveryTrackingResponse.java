package com.commercehub.delivery.dto.response;

import com.commercehub.delivery.domain.DeliveryStatus;
import com.commercehub.delivery.domain.DeliveryTracking;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DeliveryTrackingResponse {

    private Long id;
    private Long deliveryId;
    private DeliveryStatus status;
    private String location;
    private String description;

    public static DeliveryTrackingResponse from(DeliveryTracking tracking) {
        return DeliveryTrackingResponse.builder()
                .id(tracking.getId())
                .deliveryId(tracking.getDeliveryId())
                .status(tracking.getStatus())
                .location(tracking.getLocation())
                .description(tracking.getDescription())
                .build();
    }
}