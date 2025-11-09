package com.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Objects;

/**
 * Request record for creating or updating a Seller.
 * Uses Java 21 record with compact canonical constructor for validation.
 */
public record SellerRequestDto(
    @NotBlank(message = "Seller zip code prefix is required")
    @Size(min = 5, max = 5, message = "Seller zip code prefix must be 5 characters")
    @Pattern(regexp = "\\d{5}", message = "Seller zip code prefix must contain only digits")
    String sellerZipCodePrefix,
    
    @NotBlank(message = "Seller city is required")
    @Size(max = 100, message = "Seller city must not exceed 100 characters")
    String sellerCity,
    
    @NotBlank(message = "Seller state is required")
    @Size(min = 2, max = 2, message = "Seller state must be 2 characters")
    @Pattern(regexp = "[A-Z]{2}", message = "Seller state must be 2 uppercase letters")
    String sellerState
) {
    public SellerRequestDto {
        // Compact canonical constructor for additional validation
        Objects.requireNonNull(sellerZipCodePrefix, "Seller zip code prefix cannot be null");
        Objects.requireNonNull(sellerCity, "Seller city cannot be null");
        Objects.requireNonNull(sellerState, "Seller state cannot be null");
        
        // Additional business validation
        if (sellerZipCodePrefix.isBlank()) {
            throw new IllegalArgumentException("Seller zip code prefix cannot be blank");
        }
        if (sellerCity.isBlank()) {
            throw new IllegalArgumentException("Seller city cannot be blank");
        }
        if (sellerState.isBlank()) {
            throw new IllegalArgumentException("Seller state cannot be blank");
        }
    }
} 