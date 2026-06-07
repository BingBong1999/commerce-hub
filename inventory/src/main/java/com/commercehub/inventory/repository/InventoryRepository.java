package com.commercehub.inventory.repository;

import com.commercehub.inventory.domain.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductIdAndProductOptionId(Long productId, Long productOptionId);

    @Modifying
    @Query("""            
        UPDATE Inventory i
        SET i.reservedQty = i.reservedQty + :quantity
        WHERE i.productId = :productId
          AND i.productOptionId = :productOptionId
          AND i.quantity - i.reservedQty >= :quantity
    """)
    int reserve( Long productId, Long productOptionId, Integer quantity );


}