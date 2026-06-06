package com.commercehub.inventory.repository;

import com.commercehub.inventory.domain.InventoryHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, Long> {

    List<InventoryHistory> findByInventoryId(Long inventoryId);
}