package com.marketplace.dto.response;

import java.util.UUID;

/**
 * Outgoing payload representing a Seller.
 * Using Java 21 record for immutability and conciseness.
 */
public record SellerResponseDto(
    UUID sellerId,
    String sellerZipCodePrefix,
    String sellerCity,
    String sellerState,
    Integer orderCount // Additional field for convenience
) {} 