package com.marketplace.dto.response;

import java.util.UUID;

/**
 * Outgoing payload representing a Customer.
 * Using Java 21 record for immutability and conciseness.
 */
public record CustomerResponseDto(
    UUID customerId,
    String customerUniqueId,
    String customerZipCodePrefix,
    String customerCity,
    String customerState
) {}
