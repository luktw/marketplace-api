package com.marketplace.entity;

import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for OrderPayment entity
 * Tests entity behavior, composite key functionality, and business logic
 */
@DisplayName("OrderPayment Entity Tests")
class OrderPaymentTest {

    @Nested
    @DisplayName("Composite Key Tests")
    class CompositeKeyTests {

        @Test
        @DisplayName("Should create and validate composite key")
        void shouldCreateAndValidateCompositeKey() {
            // Given
            UUID orderId = UUID.randomUUID();
            Integer paymentSequential = 1;

            // When
            OrderPayment.OrderPaymentId compositeKey = new OrderPayment.OrderPaymentId(orderId, paymentSequential);

            // Then
            assertThat(compositeKey).isNotNull();
            assertThat(compositeKey.getOrderId()).isEqualTo(orderId);
            assertThat(compositeKey.getPaymentSequential()).isEqualTo(paymentSequential);
        }

        @Test
        @DisplayName("Should support equals and hashCode for composite key")
        void shouldSupportEqualsAndHashCodeForCompositeKey() {
            // Given
            UUID orderId = UUID.randomUUID();
            Integer paymentSequential = 1;

            OrderPayment.OrderPaymentId key1 = new OrderPayment.OrderPaymentId(orderId, paymentSequential);
            OrderPayment.OrderPaymentId key2 = new OrderPayment.OrderPaymentId(orderId, paymentSequential);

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

            OrderPayment.OrderPaymentId key1 = new OrderPayment.OrderPaymentId(orderId1, 1);
            OrderPayment.OrderPaymentId key2 = new OrderPayment.OrderPaymentId(orderId2, 1);
            OrderPayment.OrderPaymentId key3 = new OrderPayment.OrderPaymentId(orderId1, 2);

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
            OrderPayment.OrderPaymentId compositeKey = new OrderPayment.OrderPaymentId(orderId, 1);

            // When
            String toString = compositeKey.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("OrderPaymentId");
            assertThat(toString).contains(orderId.toString());
            assertThat(toString).contains("1");
        }
    }

    @Nested
    @DisplayName("Entity Behavior Tests")
    class EntityBehaviorTests {

        @Test
        @DisplayName("Should support equals and hashCode")
        void shouldSupportEqualsAndHashCode() {
            // Given
            UUID orderId = UUID.randomUUID();

            OrderPayment payment1 = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentSequential(1)
                    .paymentValue(new BigDecimal("100.00"))
                    .build();

            OrderPayment payment2 = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentSequential(1)
                    .paymentValue(new BigDecimal("100.00"))
                    .build();

            // Then
            assertThat(payment1).isEqualTo(payment2);
            assertThat(payment1.hashCode()).isEqualTo(payment2.hashCode());
        }

        @Test
        @DisplayName("Should support toString")
        void shouldSupportToString() {
            // Given
            UUID orderId = UUID.randomUUID();

            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentValue(new BigDecimal("199.99"))
                    .paymentType("CREDIT_CARD")
                    .build();

            // When
            String toString = orderPayment.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("OrderPayment");
            assertThat(toString).contains("199.99");
            assertThat(toString).contains("CREDIT_CARD");
        }

        @Test
        @DisplayName("Should handle null values gracefully")
        void shouldHandleNullValues() {
            // When
            OrderPayment orderPayment = OrderPayment.builder()
                    .orderId(UUID.randomUUID())
                    .paymentSequential(1)
                    .paymentType(null)
                    .paymentInstallments(null)
                    .paymentValue(null)
                    .build();

            // Then
            assertThat(orderPayment).isNotNull();
            assertThat(orderPayment.getPaymentType()).isNull();
            assertThat(orderPayment.getPaymentInstallments()).isNull();
            assertThat(orderPayment.getPaymentValue()).isNull();
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should validate payment types")
        void shouldValidatePaymentTypes() {
            // Given valid Brazilian payment types
            String[] validPaymentTypes = {"CREDIT_CARD", "DEBIT_CARD", "VOUCHER", "BOLETO", "PIX"};
            UUID orderId = UUID.randomUUID();

            for (String paymentType : validPaymentTypes) {
                // When
                OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                        .paymentType(paymentType)
                        .build();

                // Then
                assertThat(orderPayment.getPaymentType()).isEqualTo(paymentType);
            }
        }

        @Test
        @DisplayName("Should handle installment payments")
        void shouldHandleInstallmentPayments() {
            // Given
            UUID orderId = UUID.randomUUID();
            BigDecimal totalValue = new BigDecimal("600.00");
            int installments = 6;

            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentType("CREDIT_CARD")
                    .paymentInstallments(installments)
                    .paymentValue(totalValue)
                    .build();

            // When
            BigDecimal installmentValue = totalValue.divide(BigDecimal.valueOf(installments), 2, BigDecimal.ROUND_HALF_UP);

            // Then
            assertThat(orderPayment.getPaymentInstallments()).isEqualTo(installments);
            assertThat(installmentValue).isEqualByComparingTo(new BigDecimal("100.00"));
        }

        @Test
        @DisplayName("Should handle single payment")
        void shouldHandleSinglePayment() {
            // Given
            UUID orderId = UUID.randomUUID();

            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentType("DEBIT_CARD")
                    .paymentInstallments(1)
                    .paymentValue(new BigDecimal("150.00"))
                    .build();

            // Then
            assertThat(orderPayment.getPaymentInstallments()).isEqualTo(1);
            assertThat(orderPayment.getPaymentValue()).isEqualByComparingTo(new BigDecimal("150.00"));
        }

        @Test
        @DisplayName("Should handle multiple payments for one order")
        void shouldHandleMultiplePaymentsForOneOrder() {
            // Given
            UUID sameOrderId = UUID.randomUUID();

            OrderPayment payment1 = TestDataBuilder.defaultOrderPayment(sameOrderId)
                    .paymentSequential(1)
                    .paymentType("CREDIT_CARD")
                    .paymentValue(new BigDecimal("200.00"))
                    .build();

            OrderPayment payment2 = TestDataBuilder.defaultOrderPayment(sameOrderId)
                    .paymentSequential(2)
                    .paymentType("VOUCHER")
                    .paymentValue(new BigDecimal("50.00"))
                    .build();

            // Then
            assertThat(payment1.getOrderId()).isEqualTo(payment2.getOrderId());
            assertThat(payment1.getPaymentSequential()).isNotEqualTo(payment2.getPaymentSequential());
            assertThat(payment1.getPaymentType()).isNotEqualTo(payment2.getPaymentType());

            // Combined payment value
            BigDecimal totalPaid = payment1.getPaymentValue().add(payment2.getPaymentValue());
            assertThat(totalPaid).isEqualByComparingTo(new BigDecimal("250.00"));
        }

        @Test
        @DisplayName("Should handle high precision monetary values")
        void shouldHandleHighPrecisionMonetaryValues() {
            // Given
            UUID orderId = UUID.randomUUID();

            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentValue(new BigDecimal("99.99"))
                    .build();

            // Then
            assertThat(orderPayment.getPaymentValue().scale()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should handle zero payment value")
        void shouldHandleZeroPaymentValue() {
            // Given
            UUID orderId = UUID.randomUUID();

            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentValue(BigDecimal.ZERO)
                    .build();

            // Then
            assertThat(orderPayment.getPaymentValue()).isEqualByComparingTo(BigDecimal.ZERO);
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
            BigDecimal maxValue = new BigDecimal("99999999.99");

            // When
            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentValue(maxValue)
                    .build();

            // Then
            assertThat(orderPayment.getPaymentValue()).isEqualByComparingTo(maxValue);
        }

        @Test
        @DisplayName("Should handle negative payment sequential")
        void shouldHandleNegativePaymentSequential() {
            // Given
            UUID orderId = UUID.randomUUID();

            // When
            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentSequential(-1)
                    .build();

            // Then
            assertThat(orderPayment.getPaymentSequential()).isEqualTo(-1);
        }

        @Test
        @DisplayName("Should handle maximum installments")
        void shouldHandleMaximumInstallments() {
            // Given
            UUID orderId = UUID.randomUUID();
            int maxInstallments = 24;

            // When
            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentInstallments(maxInstallments)
                    .paymentValue(new BigDecimal("2400.00"))
                    .build();

            // Then
            assertThat(orderPayment.getPaymentInstallments()).isEqualTo(maxInstallments);

            // Calculate installment value
            BigDecimal installmentValue = orderPayment.getPaymentValue()
                    .divide(BigDecimal.valueOf(maxInstallments), 2, BigDecimal.ROUND_HALF_UP);
            assertThat(installmentValue).isEqualByComparingTo(new BigDecimal("100.00"));
        }

        @Test
        @DisplayName("Should handle special characters in payment type")
        void shouldHandleSpecialCharactersInPaymentType() {
            // Given
            UUID orderId = UUID.randomUUID();
            String specialPaymentType = "CARTÃO_DE_CRÉDITO";

            // When
            OrderPayment orderPayment = TestDataBuilder.defaultOrderPayment(orderId)
                    .paymentType(specialPaymentType)
                    .build();

            // Then
            assertThat(orderPayment.getPaymentType()).isEqualTo(specialPaymentType);
        }
    }
}
