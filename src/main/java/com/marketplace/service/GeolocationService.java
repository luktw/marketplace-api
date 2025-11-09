package com.marketplace.service;

import com.marketplace.dto.request.GeolocationRequestDto;
import com.marketplace.dto.response.GeolocationResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface GeolocationService {
    Page<GeolocationResponseDto> list(Pageable pageable);

    Optional<GeolocationResponseDto> getById(String zipCodePrefix, BigDecimal latitude, BigDecimal longitude);

    List<GeolocationResponseDto> getByZipCodePrefix(String zipCodePrefix);

    List<GeolocationResponseDto> getByCity(String city);

    List<GeolocationResponseDto> getByState(String state);

    List<GeolocationResponseDto> getByLatitudeBetween(BigDecimal minLat, BigDecimal maxLat);

    List<GeolocationResponseDto> getByLongitudeBetween(BigDecimal minLng, BigDecimal maxLng);

    List<GeolocationResponseDto> getLocationsWithinRadius(BigDecimal latitude, BigDecimal longitude, Double radiusKm);

    Map<String, Long> countGeolocationsByState();

    List<String> getCitiesByState(String state);

    GeolocationResponseDto create(GeolocationRequestDto request);

    GeolocationResponseDto update(String zipCodePrefix, BigDecimal latitude, BigDecimal longitude, GeolocationRequestDto request);

    void delete(String zipCodePrefix, BigDecimal latitude, BigDecimal longitude);
} 