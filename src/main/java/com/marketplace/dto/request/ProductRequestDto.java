package com.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.Objects;

/**
 * Request record for creating or updating a Product.
 * Uses Java 21 record with compact canonical constructor for validation.
 */
public record ProductRequestDto(
    @NotBlank(message = "Product category name is required")
    String productCategoryName,
    
    @Positive(message = "Product name length must be positive")
    Integer productNameLength,
    
    @Positive(message = "Product description length must be positive")
    Integer productDescriptionLength,
    
    @Positive(message = "Product photos quantity must be positive")
    Integer productPhotosQty,
    
    @Positive(message = "Product weight must be positive")
    Integer productWeightG,
    
    @Positive(message = "Product length must be positive")
    Integer productLengthCm,
    
    @Positive(message = "Product height must be positive")
    Integer productHeightCm,
    
    @Positive(message = "Product width must be positive")
    Integer productWidthCm
) {
    public ProductRequestDto {
        // Compact canonical constructor for additional validation
        Objects.requireNonNull(productCategoryName, "Product category name cannot be null");
        Objects.requireNonNull(productNameLength, "Product name length cannot be null");
        Objects.requireNonNull(productDescriptionLength, "Product description length cannot be null");
        Objects.requireNonNull(productPhotosQty, "Product photos quantity cannot be null");
        Objects.requireNonNull(productWeightG, "Product weight cannot be null");
        Objects.requireNonNull(productLengthCm, "Product length cannot be null");
        Objects.requireNonNull(productHeightCm, "Product height cannot be null");
        Objects.requireNonNull(productWidthCm, "Product width cannot be null");
        
        // Additional business validation
        if (productCategoryName.isBlank()) {
            throw new IllegalArgumentException("Product category name cannot be blank");
        }
        if (productNameLength <= 0) {
            throw new IllegalArgumentException("Product name length must be positive");
        }
        if (productDescriptionLength <= 0) {
            throw new IllegalArgumentException("Product description length must be positive");
        }
        if (productPhotosQty <= 0) {
            throw new IllegalArgumentException("Product photos quantity must be positive");
        }
        if (productWeightG <= 0) {
            throw new IllegalArgumentException("Product weight must be positive");
        }
        if (productLengthCm <= 0 || productHeightCm <= 0 || productWidthCm <= 0) {
            throw new IllegalArgumentException("Product dimensions must be positive");
        }
    }
}
