package com.marketplace.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Outgoing payload representing an Order Payment.
 * Using Java 21 record for immutability and conciseness.
 */
public record OrderPaymentResponseDto(
    UUID orderId,
    Integer paymentSequential,
    String paymentType,
    Integer paymentInstallments,
    BigDecimal paymentValue,
    String orderStatus // Additional field for convenience
) {} 