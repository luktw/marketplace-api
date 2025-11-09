package com.marketplace.repository;

import com.marketplace.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, OrderItem.OrderItemId> {
    
    List<OrderItem> findByOrderId(UUID orderId);
    
    List<OrderItem> findByProductId(UUID productId);
    
    List<OrderItem> findBySellerId(UUID sellerId);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.price BETWEEN :minPrice AND :maxPrice")
    List<OrderItem> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.freightValue BETWEEN :minFreight AND :maxFreight")
    List<OrderItem> findByFreightRange(@Param("minFreight") BigDecimal minFreight, @Param("maxFreight") BigDecimal maxFreight);
    
    @Query("SELECT SUM(oi.price) FROM OrderItem oi WHERE oi.orderId = :orderId")
    BigDecimal getTotalOrderValue(@Param("orderId") UUID orderId);
    
    @Query("SELECT SUM(oi.freightValue) FROM OrderItem oi WHERE oi.orderId = :orderId")
    BigDecimal getTotalFreightValue(@Param("orderId") UUID orderId);
    
    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.sellerId = :sellerId")
    Long countBySellerId(@Param("sellerId") UUID sellerId);
    
    // Find order items by seller and price range
    @Query("SELECT oi FROM OrderItem oi WHERE oi.sellerId = :sellerId AND oi.price BETWEEN :minPrice AND :maxPrice")
    List<OrderItem> findBySellerAndPriceRange(@Param("sellerId") UUID sellerId, @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
}
