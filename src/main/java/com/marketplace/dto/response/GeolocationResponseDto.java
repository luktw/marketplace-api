package com.marketplace.dto.response;

import java.math.BigDecimal;

/**
 * Outgoing payload representing Geolocation data.
 * Using Java 21 record for immutability and conciseness.
 */
public record GeolocationResponseDto(
    String geolocationZipCodePrefix,
    BigDecimal geolocationLat,
    BigDecimal geolocationLng,
    String geolocationCity,
    String geolocationState,
    Double distanceKm // Optional field for distance calculations
) {} 