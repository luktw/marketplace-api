package com.marketplace.repository;

import com.marketplace.entity.OrderPayment;
import com.marketplace.entity.OrderPayment.OrderPaymentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface OrderPaymentRepository extends JpaRepository<OrderPayment, OrderPaymentId> {
    
    // Find payments by order ID
    List<OrderPayment> findByOrderId(UUID orderId);
    
    // Find payments by payment type
    List<OrderPayment> findByPaymentType(String paymentType);
    
    // Find payments with installments greater than a specified value
    List<OrderPayment> findByPaymentInstallmentsGreaterThan(Integer installments);
    
    // Find payments with value greater than a specified amount
    List<OrderPayment> findByPaymentValueGreaterThan(BigDecimal value);
    
    // Custom query to find total payment value by order ID
    @Query("SELECT SUM(op.paymentValue) FROM OrderPayment op WHERE op.orderId = :orderId")
    BigDecimal findTotalPaymentValueByOrderId(@Param("orderId") UUID orderId);
    
    // Custom query to find payment count by type
    @Query("SELECT op.paymentType, COUNT(op) FROM OrderPayment op GROUP BY op.paymentType")
    List<Object[]> countPaymentsByType();
    
    // Delete payments by order ID
    @Modifying
    void deleteByOrderId(UUID orderId);
} 