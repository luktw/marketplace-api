package com.marketplace.repository;

import com.marketplace.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer WHERE o.customer.customerId = :customerId")
    List<Order> findByCustomerId(@Param("customerId") UUID customerId);
    
    List<Order> findByOrderStatus(String orderStatus);
    
    List<Order> findByOrderPurchaseTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Order> findByOrderApprovedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    List<Order> findByOrderDeliveredCustomerDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer WHERE o.customer.customerId = :customerId AND o.orderStatus = :status")
    List<Order> findByCustomerIdAndStatus(@Param("customerId") UUID customerId, @Param("status") String status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus = :status")
    Long countByStatus(@Param("status") String status);
    
    @Query("SELECT o FROM Order o WHERE o.orderEstimatedDeliveryDate < CURRENT_TIMESTAMP AND o.orderStatus != 'delivered'")
    List<Order> findOverdueOrders();
    
    // Find orders by delivery status
    @Query("SELECT o FROM Order o WHERE o.orderDeliveredCustomerDate IS NOT NULL")
    List<Order> findDeliveredOrders();
    
    @Query("SELECT o FROM Order o WHERE o.orderDeliveredCustomerDate IS NULL AND o.orderApprovedAt IS NOT NULL")
    List<Order> findPendingDeliveryOrders();
}
