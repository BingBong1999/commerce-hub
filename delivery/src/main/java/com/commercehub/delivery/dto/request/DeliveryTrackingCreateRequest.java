package com.commercehub.delivery.dto.request;

import com.commercehub.delivery.domain.DeliveryStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class DeliveryTrackingCreateRequest {

    private DeliveryStatus status;
    private String location;
    private String description;
    private LocalDateTime trackedAt;
}