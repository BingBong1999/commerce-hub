package com.commercehub.delivery.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class DeliveryCreateRequest {

    private Long orderId;
    private String courier;
    private String trackingNo;
}