package com.marketplace.dto.response;

import java.util.UUID;

/**
 * Outgoing payload representing a Product.
 * Using Java 21 record for immutability and conciseness.
 */
public record ProductResponseDto(
    UUID productId,
    String productCategoryName,
    Integer productNameLength,
    Integer productDescriptionLength,
    Integer productPhotosQty,
    Integer productWeightG,
    Integer productLengthCm,
    Integer productHeightCm,
    Integer productWidthCm
) {}
