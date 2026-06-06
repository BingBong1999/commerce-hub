package com.commercehub.delivery.repository;

import com.commercehub.delivery.domain.DeliveryTracking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryTrackingRepository extends JpaRepository<DeliveryTracking, Long> {

    List<DeliveryTracking> findByDeliveryId(Long deliveryId);
}