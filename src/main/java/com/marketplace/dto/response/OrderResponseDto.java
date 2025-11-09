package com.marketplace.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Outgoing payload representing an Order.
 * Using Java 21 record for immutability and conciseness.
 */
public record OrderResponseDto(
    UUID orderId,
    UUID customerId,
    String orderStatus,
    LocalDateTime orderPurchaseTimestamp,
    LocalDateTime orderApprovedAt,
    LocalDateTime orderDeliveredCarrierDate,
    LocalDateTime orderDeliveredCustomerDate,
    LocalDateTime orderEstimatedDeliveryDate
) {}
