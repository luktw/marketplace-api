package com.marketplace.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Outgoing payload representing an Order Item.
 * Using Java 21 record for immutability and conciseness.
 */
public record OrderItemResponseDto(
    UUID orderId,
    Integer orderItemId,
    UUID productId,
    UUID sellerId,
    LocalDateTime shippingLimitDate,
    BigDecimal price,
    BigDecimal freightValue,
    String productName, // Additional field for convenience
    String sellerName   // Additional field for convenience
) {} 