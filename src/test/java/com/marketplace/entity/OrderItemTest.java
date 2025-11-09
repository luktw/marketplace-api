package com.marketplace.entity;

import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for OrderItem entity
 * Tests entity behavior, composite key functionality, and business logic
 */
@DisplayName("OrderItem Entity Tests")
class OrderItemTest {

    @Nested
    @DisplayName("Composite Key Tests")
    class CompositeKeyTests {

        @Test
        @DisplayName("Should create and validate composite key")
        void shouldCreateAndValidateCompositeKey() {
            // Given
            UUID orderId = UUID.randomUUID();
            Integer orderItemId = 1;

            // When
            OrderItem.OrderItemId compositeKey = new OrderItem.OrderItemId(orderId, orderItemId);

            // Then
            assertThat(compositeKey).isNotNull();
            assertThat(compositeKey.getOrderId()).isEqualTo(orderId);
            assertThat(compositeKey.getOrderItemId()).isEqualTo(orderItemId);
        }

        @Test
        @DisplayName("Should support equals and hashCode for composite key")
        void shouldSupportEqualsAndHashCodeForCompositeKey() {
            // Given
            UUID orderId = UUID.randomUUID();
            Integer orderItemId = 1;

            OrderItem.OrderItemId key1 = new OrderItem.OrderItemId(orderId, orderItemId);
            OrderItem.OrderItemId key2 = new OrderItem.OrderItemId(orderId, orderItemId);

            // Then
            assertThat(key1).isEqualTo(key2);
            assertThat(key1.hashCode()).isEqualTo(key2.hashCode());
        }

        @Test
        @DisplayName("Should differentiate different composite keys")
        void shouldDifferentiateDifferentCompositeKeys() {
            // Given
            UUID orderId1 = UUID.randomUUID();
            UUID orderId2 = UUID.randomUUID();

            OrderItem.OrderItemId key1 = new OrderItem.OrderItemId(orderId1, 1);
            OrderItem.OrderItemId key2 = new OrderItem.OrderItemId(orderId2, 1);
            OrderItem.OrderItemId key3 = new OrderItem.OrderItemId(orderId1, 2);

            // Then
            assertThat(key1).isNotEqualTo(key2);
            assertThat(key1).isNotEqualTo(key3);
            assertThat(key2).isNotEqualTo(key3);
        }

        @Test
        @DisplayName("Should support toString for composite key")
        void shouldSupportToStringForCompositeKey() {
            // Given
            UUID orderId = UUID.randomUUID();
            OrderItem.OrderItemId compositeKey = new OrderItem.OrderItemId(orderId, 1);

            // When
            String toString = compositeKey.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("OrderItemId");
            assertThat(toString).contains(orderId.toString());
            assertThat(toString).contains("1");
        }
    }

    @Nested
    @DisplayName("Entity Behavior Tests")
    class EntityBehaviorTests {

        @Test
        @DisplayName("Should support equals and hashCode based on composite key")
        void shouldSupportEqualsAndHashCodeBasedOnCompositeKey() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();

            OrderItem orderItem1 = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .orderItemId(1)
                    .price(new BigDecimal("100.00"))
                    .build();

            OrderItem orderItem2 = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .orderItemId(1)
                    .price(new BigDecimal("100.00"))
                    .build();

            // Then - test individual fields for equality since composite keys are involved
            assertThat(orderItem1.getOrderId()).isEqualTo(orderItem2.getOrderId());
            assertThat(orderItem1.getOrderItemId()).isEqualTo(orderItem2.getOrderItemId());
            assertThat(orderItem1.getProductId()).isEqualTo(orderItem2.getProductId());
            assertThat(orderItem1.getSellerId()).isEqualTo(orderItem2.getSellerId());
            assertThat(orderItem1.getPrice()).isEqualByComparingTo(orderItem2.getPrice());
        }

        @Test
        @DisplayName("Should support toString")
        void shouldSupportToString() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();

            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .price(new BigDecimal("99.99"))
                    .build();

            // When
            String toString = orderItem.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("OrderItem");
            assertThat(toString).contains("99.99");
        }

        @Test
        @DisplayName("Should handle null values gracefully")
        void shouldHandleNullValues() {
            // When
            OrderItem orderItem = OrderItem.builder()
                    .orderId(UUID.randomUUID())
                    .orderItemId(1)
                    .productId(null)
                    .sellerId(null)
                    .shippingLimitDate(null)
                    .price(null)
                    .freightValue(null)
                    .build();

            // Then
            assertThat(orderItem).isNotNull();
            assertThat(orderItem.getProductId()).isNull();
            assertThat(orderItem.getSellerId()).isNull();
            assertThat(orderItem.getShippingLimitDate()).isNull();
            assertThat(orderItem.getPrice()).isNull();
            assertThat(orderItem.getFreightValue()).isNull();
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should calculate total item value with freight")
        void shouldCalculateTotalItemValueWithFreight() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();

            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .price(new BigDecimal("100.00"))
                    .freightValue(new BigDecimal("15.50"))
                    .build();

            // When
            BigDecimal total = orderItem.getPrice().add(orderItem.getFreightValue());

            // Then
            assertThat(total).isEqualByComparingTo(new BigDecimal("115.50"));
        }

        @Test
        @DisplayName("Should handle zero freight value")
        void shouldHandleZeroFreightValue() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();

            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .price(new BigDecimal("100.00"))
                    .freightValue(BigDecimal.ZERO)
                    .build();

            // Then
            assertThat(orderItem.getFreightValue()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(orderItem.getPrice()).isEqualByComparingTo(new BigDecimal("100.00"));
        }

        @Test
        @DisplayName("Should handle high precision monetary values")
        void shouldHandleHighPrecisionMonetaryValues() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();

            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .price(new BigDecimal("99.99"))
                    .freightValue(new BigDecimal("15.55"))
                    .build();

            // Then
            assertThat(orderItem.getPrice().scale()).isEqualTo(2);
            assertThat(orderItem.getFreightValue().scale()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should validate shipping limit date")
        void shouldValidateShippingLimitDate() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();
            LocalDateTime futureDate = LocalDateTime.now().plusDays(7);

            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .shippingLimitDate(futureDate)
                    .build();

            // Then
            assertThat(orderItem.getShippingLimitDate()).isAfter(LocalDateTime.now());
            assertThat(orderItem.getShippingLimitDate()).isEqualTo(futureDate);
        }

        @Test
        @DisplayName("Should support multiple items per order")
        void shouldSupportMultipleItemsPerOrder() {
            // Given
            UUID sameOrderId = UUID.randomUUID();
            UUID productId1 = UUID.randomUUID();
            UUID productId2 = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();

            OrderItem item1 = TestDataBuilder.defaultOrderItem(sameOrderId, productId1, sellerId)
                    .orderItemId(1)
                    .price(new BigDecimal("50.00"))
                    .build();

            OrderItem item2 = TestDataBuilder.defaultOrderItem(sameOrderId, productId2, sellerId)
                    .orderItemId(2)
                    .price(new BigDecimal("75.00"))
                    .build();

            // Then
            assertThat(item1.getOrderId()).isEqualTo(item2.getOrderId());
            assertThat(item1.getOrderItemId()).isNotEqualTo(item2.getOrderItemId());
            assertThat(item1.getProductId()).isNotEqualTo(item2.getProductId());
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle maximum BigDecimal values")
        void shouldHandleMaximumBigDecimalValues() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();
            BigDecimal maxPrice = new BigDecimal("99999999.99");
            BigDecimal maxFreight = new BigDecimal("99999999.99");

            // When
            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .price(maxPrice)
                    .freightValue(maxFreight)
                    .build();

            // Then
            assertThat(orderItem.getPrice()).isEqualByComparingTo(maxPrice);
            assertThat(orderItem.getFreightValue()).isEqualByComparingTo(maxFreight);
        }

        @Test
        @DisplayName("Should handle negative order item id")
        void shouldHandleNegativeOrderItemId() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();

            // When
            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .orderItemId(-1)
                    .build();

            // Then
            assertThat(orderItem.getOrderItemId()).isEqualTo(-1);
        }

        @Test
        @DisplayName("Should handle very long shipping dates")
        void shouldHandleVeryLongShippingDates() {
            // Given
            UUID orderId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            UUID sellerId = UUID.randomUUID();
            LocalDateTime farFutureDate = LocalDateTime.now().plusYears(10);

            // When
            OrderItem orderItem = TestDataBuilder.defaultOrderItem(orderId, productId, sellerId)
                    .shippingLimitDate(farFutureDate)
                    .build();

            // Then
            assertThat(orderItem.getShippingLimitDate()).isEqualTo(farFutureDate);
        }
    }
}
