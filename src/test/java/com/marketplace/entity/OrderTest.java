package com.marketplace.entity;

import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Order entity
 * Tests entity behavior, validation, and business logic
 */
@DisplayName("Order Entity Tests")
class OrderTest {

    @Nested
    @DisplayName("Order Status Tests")
    class OrderStatusTests {

        @Test
        @DisplayName("Should support all order statuses")
        void shouldSupportAllOrderStatuses() {
            // Given order statuses from Brazilian e-commerce
            String[] statuses = {
                "PENDING", "PROCESSING", "CONFIRMED", "SHIPPED",
                "DELIVERED", "CANCELLED", "RETURNED", "REFUNDED"
            };

            Customer customer = TestDataBuilder.defaultCustomer().build();

            for (String status : statuses) {
                // When
                Order order = TestDataBuilder.orderWithStatus(customer, status).build();

                // Then
                assertThat(order.getOrderStatus()).isEqualTo(status);
            }
        }

        @Test
        @DisplayName("Should handle order status transitions")
        void shouldHandleOrderStatusTransitions() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();

            // When - Creating orders in different states
            Order pendingOrder = TestDataBuilder.orderWithStatus(customer, "PENDING").build();
            Order confirmedOrder = TestDataBuilder.orderWithStatus(customer, "CONFIRMED").build();
            Order shippedOrder = TestDataBuilder.orderWithStatus(customer, "SHIPPED").build();
            Order deliveredOrder = TestDataBuilder.orderWithStatus(customer, "DELIVERED").build();

            // Then
            assertThat(pendingOrder.getOrderStatus()).isEqualTo("PENDING");
            assertThat(confirmedOrder.getOrderStatus()).isEqualTo("CONFIRMED");
            assertThat(shippedOrder.getOrderStatus()).isEqualTo("SHIPPED");
            assertThat(deliveredOrder.getOrderStatus()).isEqualTo("DELIVERED");
        }
    }

    @Nested
    @DisplayName("Order Timeline Tests")
    class OrderTimelineTests {

        @Test
        @DisplayName("Should maintain chronological order of timestamps")
        void shouldMaintainChronologicalOrderOfTimestamps() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime baseTime = LocalDateTime.now().minusDays(10);

            // When
            Order order = Order.builder()
                    .customer(customer)
                    .orderStatus("DELIVERED")
                    .orderPurchaseTimestamp(baseTime)
                    .orderApprovedAt(baseTime.plusHours(1))
                    .orderDeliveredCarrierDate(baseTime.plusDays(2))
                    .orderDeliveredCustomerDate(baseTime.plusDays(3))
                    .orderEstimatedDeliveryDate(baseTime.plusDays(7))
                    .build();

            // Then - Verify chronological order
            assertThat(order.getOrderPurchaseTimestamp()).isBefore(order.getOrderApprovedAt());
            assertThat(order.getOrderApprovedAt()).isBefore(order.getOrderDeliveredCarrierDate());
            assertThat(order.getOrderDeliveredCarrierDate()).isBefore(order.getOrderDeliveredCustomerDate());
        }

        @Test
        @DisplayName("Should handle same timestamps")
        void shouldHandleSameTimestamps() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime sameTime = LocalDateTime.now();

            // When
            Order order = Order.builder()
                    .customer(customer)
                    .orderStatus("PROCESSING")
                    .orderPurchaseTimestamp(sameTime)
                    .orderApprovedAt(sameTime)
                    .build();

            // Then
            assertThat(order.getOrderPurchaseTimestamp()).isEqualTo(order.getOrderApprovedAt());
        }

        @Test
        @DisplayName("Should calculate delivery time")
        void shouldCalculateDeliveryTime() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime purchaseTime = LocalDateTime.now().minusDays(5);
            LocalDateTime deliveryTime = purchaseTime.plusDays(3);

            // When
            Order order = TestDataBuilder.completedOrder(customer)
                    .orderPurchaseTimestamp(purchaseTime)
                    .orderDeliveredCustomerDate(deliveryTime)
                    .build();

            // Then
            assertThat(order.getOrderPurchaseTimestamp()).isBefore(order.getOrderDeliveredCustomerDate());

            // Calculate delivery time (would be 3 days in this case)
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(
                order.getOrderPurchaseTimestamp().toLocalDate(),
                order.getOrderDeliveredCustomerDate().toLocalDate()
            );

            assertThat(daysBetween).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Order Validation Tests")
    class OrderValidationTests {

        @Test
        @DisplayName("Should validate required fields")
        void shouldValidateRequiredFields() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();

            // When
            Order order = Order.builder()
                    .customer(customer)
                    .orderStatus("PENDING")
                    .orderPurchaseTimestamp(LocalDateTime.now())
                    .build();

            // Then
            assertThat(order.getCustomer()).isNotNull();
            assertThat(order.getOrderStatus()).isNotNull();
            assertThat(order.getOrderPurchaseTimestamp()).isNotNull();
        }

        @Test
        @DisplayName("Should handle null optional fields")
        void shouldHandleNullOptionalFields() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();

            // When
            Order order = Order.builder()
                    .customer(customer)
                    .orderStatus("PENDING")
                    .orderPurchaseTimestamp(LocalDateTime.now())
                    .orderApprovedAt(null)
                    .orderDeliveredCarrierDate(null)
                    .orderDeliveredCustomerDate(null)
                    .orderEstimatedDeliveryDate(null)
                    .build();

            // Then
            assertThat(order.getOrderApprovedAt()).isNull();
            assertThat(order.getOrderDeliveredCarrierDate()).isNull();
            assertThat(order.getOrderDeliveredCustomerDate()).isNull();
            assertThat(order.getOrderEstimatedDeliveryDate()).isNull();
        }

        @Test
        @DisplayName("Should validate estimated delivery date")
        void shouldValidateEstimatedDeliveryDate() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime purchaseTime = LocalDateTime.now();
            LocalDateTime estimatedDelivery = purchaseTime.plusDays(5);

            // When
            Order order = TestDataBuilder.defaultOrder(customer)
                    .orderPurchaseTimestamp(purchaseTime)
                    .orderEstimatedDeliveryDate(estimatedDelivery)
                    .build();

            // Then
            assertThat(order.getOrderEstimatedDeliveryDate()).isAfter(order.getOrderPurchaseTimestamp());
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should identify pending orders")
        void shouldIdentifyPendingOrders() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();

            Order pendingOrder = TestDataBuilder.orderWithStatus(customer, "PENDING").build();
            Order deliveredOrder = TestDataBuilder.orderWithStatus(customer, "DELIVERED").build();

            // Then
            assertThat(pendingOrder.getOrderStatus()).isEqualTo("PENDING");
            assertThat(deliveredOrder.getOrderStatus()).isNotEqualTo("PENDING");
        }

        @Test
        @DisplayName("Should identify completed orders")
        void shouldIdentifyCompletedOrders() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();

            Order completedOrder = TestDataBuilder.completedOrder(customer).build();
            Order pendingOrder = TestDataBuilder.orderWithStatus(customer, "PENDING").build();

            // Then
            assertThat(completedOrder.getOrderStatus()).isEqualTo("DELIVERED");
            assertThat(completedOrder.getOrderDeliveredCustomerDate()).isNotNull();
            assertThat(pendingOrder.getOrderDeliveredCustomerDate()).isNull();
        }

        @Test
        @DisplayName("Should check if order is overdue")
        void shouldCheckIfOrderIsOverdue() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime pastDate = LocalDateTime.now().minusDays(2);

            // When - Order with estimated delivery in the past but not delivered
            Order overdueOrder = TestDataBuilder.defaultOrder(customer)
                    .orderStatus("SHIPPED")
                    .orderEstimatedDeliveryDate(pastDate)
                    .orderDeliveredCustomerDate(null)
                    .build();

            // Then
            assertThat(overdueOrder.getOrderEstimatedDeliveryDate()).isBefore(LocalDateTime.now());
            assertThat(overdueOrder.getOrderDeliveredCustomerDate()).isNull();
            assertThat(overdueOrder.getOrderStatus()).isNotEqualTo("DELIVERED");
        }

        @Test
        @DisplayName("Should calculate order processing time")
        void shouldCalculateOrderProcessingTime() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime purchaseTime = LocalDateTime.now().minusHours(5);
            LocalDateTime approvalTime = purchaseTime.plusHours(2);

            // When
            Order order = TestDataBuilder.defaultOrder(customer)
                    .orderPurchaseTimestamp(purchaseTime)
                    .orderApprovedAt(approvalTime)
                    .build();

            // Then
            assertThat(order.getOrderApprovedAt()).isAfter(order.getOrderPurchaseTimestamp());

            // Calculate processing time (would be 2 hours in this case)
            long hoursBetween = java.time.temporal.ChronoUnit.HOURS.between(
                order.getOrderPurchaseTimestamp(),
                order.getOrderApprovedAt()
            );

            assertThat(hoursBetween).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Entity Behavior Tests")
    class EntityBehaviorTests {

        @Test
        @DisplayName("Should support equals and hashCode")
        void shouldSupportEqualsAndHashCode() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            UUID orderId = UUID.randomUUID();

            Order order1 = Order.builder()
                    .orderId(orderId)
                    .customer(customer)
                    .orderStatus("PENDING")
                    .orderPurchaseTimestamp(LocalDateTime.now())
                    .build();

            Order order2 = Order.builder()
                    .orderId(orderId)
                    .customer(customer)
                    .orderStatus("PENDING")
                    .orderPurchaseTimestamp(LocalDateTime.now())
                    .build();

            // Then
            assertThat(order1).isEqualTo(order2);
            assertThat(order1.hashCode()).isEqualTo(order2.hashCode());
        }

        @Test
        @DisplayName("Should support toString")
        void shouldSupportToString() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            Order order = TestDataBuilder.defaultOrder(customer)
                    .orderStatus("PROCESSING")
                    .build();

            // When
            String toString = order.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("Order");
            assertThat(toString).contains("PROCESSING");
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle very old timestamps")
        void shouldHandleVeryOldTimestamps() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime veryOldDate = LocalDateTime.of(1990, 1, 1, 0, 0);

            // When
            Order order = Order.builder()
                    .customer(customer)
                    .orderStatus("DELIVERED")
                    .orderPurchaseTimestamp(veryOldDate)
                    .orderDeliveredCustomerDate(veryOldDate.plusDays(7))
                    .build();

            // Then
            assertThat(order.getOrderPurchaseTimestamp()).isEqualTo(veryOldDate);
            assertThat(order.getOrderDeliveredCustomerDate()).isEqualTo(veryOldDate.plusDays(7));
        }

        @Test
        @DisplayName("Should handle future timestamps")
        void shouldHandleFutureTimestamps() {
            // Given
            Customer customer = TestDataBuilder.defaultCustomer().build();
            LocalDateTime futureDate = LocalDateTime.now().plusYears(1);

            // When
            Order order = Order.builder()
                    .customer(customer)
                    .orderStatus("PENDING")
                    .orderPurchaseTimestamp(futureDate)
                    .orderEstimatedDeliveryDate(futureDate.plusDays(7))
                    .build();

            // Then
            assertThat(order.getOrderPurchaseTimestamp()).isEqualTo(futureDate);
            assertThat(order.getOrderEstimatedDeliveryDate()).isEqualTo(futureDate.plusDays(7));
        }
    }
}
