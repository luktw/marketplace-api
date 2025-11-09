package com.marketplace.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Request record for creating or updating a Geolocation.
 * Uses Java 21 record with compact canonical constructor for validation.
 */
public record GeolocationRequestDto(
    @NotBlank(message = "Zip code prefix is required")
    @Size(min = 5, max = 5, message = "Zip code prefix must be 5 characters")
    @Pattern(regexp = "\\d{5}", message = "Zip code prefix must contain only digits")
    String geolocationZipCodePrefix,
    
    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be greater than or equal to -90")
    @DecimalMax(value = "90.0", message = "Latitude must be less than or equal to 90")
    BigDecimal geolocationLat,
    
    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be greater than or equal to -180")
    @DecimalMax(value = "180.0", message = "Longitude must be less than or equal to 180")
    BigDecimal geolocationLng,
    
    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    String geolocationCity,
    
    @NotBlank(message = "State is required")
    @Size(min = 2, max = 2, message = "State must be 2 characters")
    @Pattern(regexp = "[A-Z]{2}", message = "State must be 2 uppercase letters")
    String geolocationState
) {
    public GeolocationRequestDto {
        // Compact canonical constructor for additional validation
        Objects.requireNonNull(geolocationZipCodePrefix, "Zip code prefix cannot be null");
        Objects.requireNonNull(geolocationLat, "Latitude cannot be null");
        Objects.requireNonNull(geolocationLng, "Longitude cannot be null");
        Objects.requireNonNull(geolocationCity, "City cannot be null");
        Objects.requireNonNull(geolocationState, "State cannot be null");
        
        // Additional business validation
        if (geolocationZipCodePrefix.isBlank()) {
            throw new IllegalArgumentException("Zip code prefix cannot be blank");
        }
        if (geolocationCity.isBlank()) {
            throw new IllegalArgumentException("City cannot be blank");
        }
        if (geolocationState.isBlank()) {
            throw new IllegalArgumentException("State cannot be blank");
        }
        
        // Validate coordinate ranges
        if (geolocationLat.compareTo(new BigDecimal("-90")) < 0 || geolocationLat.compareTo(new BigDecimal("90")) > 0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (geolocationLng.compareTo(new BigDecimal("-180")) < 0 || geolocationLng.compareTo(new BigDecimal("180")) > 0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
    }
} 