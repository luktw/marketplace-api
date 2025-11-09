package com.marketplace.repository;

import com.marketplace.entity.Order;
import com.marketplace.entity.OrderPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for OrderPaymentRepository
 * Tests custom queries for payment filtering and aggregation
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Order Payment Repository Tests")
class OrderPaymentRepositoryTest {

    private final TestEntityManager entityManager;
    private final OrderPaymentRepository orderPaymentRepository;

    private UUID orderId;

    OrderPaymentRepositoryTest(
            @Autowired TestEntityManager entityManager,
            @Autowired OrderPaymentRepository orderPaymentRepository) {
        this.entityManager = entityManager;
        this.orderPaymentRepository = orderPaymentRepository;
    }

    @BeforeEach
    void setUp() {
        // Create an order first
        Order order = Order.builder()
                .orderStatus("processing")
                .orderPurchaseTimestamp(LocalDateTime.now())
                .orderEstimatedDeliveryDate(LocalDateTime.now().plusDays(7))
                .build();
        order = entityManager.persist(order);
        orderId = order.getOrderId();

        // Create sample order payments
        OrderPayment payment1 = OrderPayment.builder()
                .orderId(orderId)
                .paymentSequential(1)
                .paymentType("credit_card")
                .paymentInstallments(3)
                .paymentValue(new BigDecimal("150.00"))
                .order(order)
                .build();

        OrderPayment payment2 = OrderPayment.builder()
                .orderId(orderId)
                .paymentSequential(2)
                .paymentType("voucher")
                .paymentInstallments(1)
                .paymentValue(new BigDecimal("50.00"))
                .order(order)
                .build();

        entityManager.persist(payment1);
        entityManager.persist(payment2);
        entityManager.flush();
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find payments by order ID")
        void shouldFindPaymentsByOrderId() {
            // When
            List<OrderPayment> result = orderPaymentRepository.findByOrderId(orderId);

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getPaymentType()).isIn("credit_card", "voucher");
        }

        @Test
        @DisplayName("Should find payments by type")
        void shouldFindPaymentsByType() {
            // When
            List<OrderPayment> result = orderPaymentRepository.findByPaymentType("credit_card");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getPaymentInstallments()).isEqualTo(3);
        }

        @Test
        @DisplayName("Should find payments with installments greater than threshold")
        void shouldFindPaymentsByInstallmentsGreaterThan() {
            // When
            List<OrderPayment> result = orderPaymentRepository.findByPaymentInstallmentsGreaterThan(2);

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getPaymentType()).isEqualTo("credit_card");
        }

        @Test
        @DisplayName("Should find payments with value greater than threshold")
        void shouldFindPaymentsByValueGreaterThan() {
            // When
            List<OrderPayment> result = orderPaymentRepository.findByPaymentValueGreaterThan(new BigDecimal("100.00"));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getPaymentType()).isEqualTo("credit_card");
        }

        @Test
        @DisplayName("Should calculate total payment value by order ID")
        void shouldCalculateTotalPaymentValueByOrderId() {
            // When
            BigDecimal result = orderPaymentRepository.findTotalPaymentValueByOrderId(orderId);

            // Then
            assertThat(result).isEqualTo(new BigDecimal("200.00"));
        }

        @Test
        @DisplayName("Should count payments by type")
        void shouldCountPaymentsByType() {
            // When
            List<Object[]> result = orderPaymentRepository.countPaymentsByType();

            // Then
            assertThat(result).hasSize(2);

            // Convert results to a more readable format for assertion
            boolean foundCreditCard = false;
            boolean foundVoucher = false;

            for (Object[] row : result) {
                String type = (String) row[0];
                Long count = (Long) row[1];

                if ("credit_card".equals(type)) {
                    assertThat(count).isEqualTo(1L);
                    foundCreditCard = true;
                } else if ("voucher".equals(type)) {
                    assertThat(count).isEqualTo(1L);
                    foundVoucher = true;
                }
            }

            assertThat(foundCreditCard).isTrue();
            assertThat(foundVoucher).isTrue();
        }

        @Test
        @DisplayName("Should delete payments by order ID")
        void shouldDeletePaymentsByOrderId() {
            // When
            orderPaymentRepository.deleteByOrderId(orderId);
            entityManager.flush();

            // Then
            List<OrderPayment> remaining = orderPaymentRepository.findByOrderId(orderId);
            assertThat(remaining).isEmpty();
        }
    }
}
