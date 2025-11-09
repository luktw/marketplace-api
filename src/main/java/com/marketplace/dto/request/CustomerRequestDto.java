package com.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Objects;

/**
 * Request record for creating or updating a Customer.
 * Uses Java 21 record with compact canonical constructor for validation.
 */
public record CustomerRequestDto(
    @NotBlank(message = "Customer unique ID is required")
    String customerUniqueId,
    
    @NotBlank(message = "ZIP code prefix is required")
    @Pattern(regexp = "\\d{5}", message = "ZIP code prefix must be 5 digits")
    String customerZipCodePrefix,
    
    @NotBlank(message = "Customer city is required")
    String customerCity,
    
    @NotBlank(message = "Customer state is required")
    String customerState
) {
    public CustomerRequestDto {
        // Compact canonical constructor for additional validation
        Objects.requireNonNull(customerUniqueId, "Customer unique ID cannot be null");
        Objects.requireNonNull(customerZipCodePrefix, "ZIP code prefix cannot be null");
        Objects.requireNonNull(customerCity, "Customer city cannot be null");
        Objects.requireNonNull(customerState, "Customer state cannot be null");
        
        // Additional business validation
        if (customerUniqueId.isBlank()) {
            throw new IllegalArgumentException("Customer unique ID cannot be blank");
        }
        if (customerCity.isBlank()) {
            throw new IllegalArgumentException("Customer city cannot be blank");
        }
        if (customerState.isBlank()) {
            throw new IllegalArgumentException("Customer state cannot be blank");
        }
    }
}
