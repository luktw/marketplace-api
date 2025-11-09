package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "order_payments")
@IdClass(OrderPayment.OrderPaymentId.class)
public class OrderPayment {
    
    @Id
    @Column(name = "order_id")
    private UUID orderId;

    @Id
    @Column(name = "payment_sequential")
    private Integer paymentSequential;

    @Column(name = "payment_type")
    private String paymentType;

    @Column(name = "payment_installments")
    private Integer paymentInstallments;

    @Column(name = "payment_value", precision = 10, scale = 2)
    private BigDecimal paymentValue;

    // Foreign key relationship to order using @MapsId
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("orderId")
    @JoinColumn(name = "order_id")
    private Order order;

    // Composite primary key class
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderPaymentId implements Serializable {
        private UUID orderId;
        private Integer paymentSequential;
    }
}
