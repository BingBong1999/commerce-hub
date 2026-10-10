package com.commercehub.product.repository;

import com.commercehub.product.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query(value = """
        SELECT *
        FROM (
            SELECT product_id, SUM(quantity)
            FROM order_item
            GROUP BY product_id
            ORDER BY SUM(quantity) DESC
            LIMIT 50
            ) A, PRODUCT B
        WHERE A.product_id = B.id

    """, nativeQuery = true)
    List<Product> getRankingProducts();
}