package com.commercehub.delivery.dto.response;

import com.commercehub.delivery.domain.Delivery;
import com.commercehub.delivery.domain.DeliveryStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DeliveryResponse {

    private Long id;
    private Long orderId;
    private String courier;
    private String trackingNo;
    private DeliveryStatus status;

    public static DeliveryResponse from(Delivery delivery) {
        return DeliveryResponse.builder()
                .id(delivery.getId())
                .orderId(delivery.getOrderId())
                .courier(delivery.getCourier())
                .trackingNo(delivery.getTrackingNo())
                .status(delivery.getStatus())
                .build();
    }
}