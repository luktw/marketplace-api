package com.marketplace.service;

import com.marketplace.dto.request.GeolocationRequestDto;
import com.marketplace.dto.response.GeolocationResponseDto;
import com.marketplace.entity.Geolocation;
import com.marketplace.entity.Geolocation.GeolocationId;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.GeolocationMapper;
import com.marketplace.repository.GeolocationRepository;
import com.marketplace.service.impl.GeolocationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeolocationServiceImplTest {

    @Mock
    private GeolocationRepository geolocationRepository;

    @Mock
    private GeolocationMapper geolocationMapper;

    @InjectMocks
    private GeolocationServiceImpl geolocationService;

    private String zipCodePrefix;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Geolocation geolocation;
    private GeolocationId geolocationId;
    private GeolocationRequestDto requestDto;
    private GeolocationResponseDto responseDto;

    @BeforeEach
    void setUp() {
        zipCodePrefix = "01310";
        latitude = new BigDecimal("-23.5505");
        longitude = new BigDecimal("-46.6333");

        geolocationId = new GeolocationId(zipCodePrefix, latitude, longitude);

        geolocation = Geolocation.builder()
                .geolocationZipCodePrefix(zipCodePrefix)
                .geolocationLat(latitude)
                .geolocationLng(longitude)
                .geolocationCity("São Paulo")
                .geolocationState("SP")
                .build();

        requestDto = new GeolocationRequestDto(
            "01310",
            new BigDecimal("-23.5505"),
            new BigDecimal("-46.6333"),
            "São Paulo",
            "SP"
        );

        responseDto = new GeolocationResponseDto(
                zipCodePrefix,
                latitude,
                longitude,
                "São Paulo",
                "SP",
                null
        );
    }

    @Test
    void shouldReturnPageOfGeolocationsWhenListing() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Geolocation> geolocations = List.of(geolocation);
        Page<Geolocation> page = new PageImpl<>(geolocations, pageable, geolocations.size());

        when(geolocationRepository.findAll(pageable)).thenReturn(page);
        when(geolocationMapper.toDto(any(Geolocation.class))).thenReturn(responseDto);

        Page<GeolocationResponseDto> result = geolocationService.list(pageable);

        assertThat(result).isNotEmpty();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0)).isEqualTo(responseDto);
        verify(geolocationRepository).findAll(pageable);
    }

    @Test
    void shouldReturnGeolocationWhenFoundById() {
        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.of(geolocation));
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        Optional<GeolocationResponseDto> result = geolocationService.getById(zipCodePrefix, latitude, longitude);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(responseDto);
        verify(geolocationRepository).findById(geolocationId);
    }

    @Test
    void shouldReturnEmptyOptionalWhenGeolocationNotFoundById() {
        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.empty());

        Optional<GeolocationResponseDto> result = geolocationService.getById(zipCodePrefix, latitude, longitude);

        assertThat(result).isEmpty();
        verify(geolocationRepository).findById(geolocationId);
    }

    @Test
    void shouldReturnGeolocationsByZipCodePrefix() {
        List<Geolocation> geolocations = List.of(geolocation);

        when(geolocationRepository.findByGeolocationZipCodePrefix(zipCodePrefix)).thenReturn(geolocations);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        List<GeolocationResponseDto> result = geolocationService.getByZipCodePrefix(zipCodePrefix);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(geolocationRepository).findByGeolocationZipCodePrefix(zipCodePrefix);
    }

    @Test
    void shouldReturnGeolocationsByCity() {
        String city = "São Paulo";
        List<Geolocation> geolocations = List.of(geolocation);

        when(geolocationRepository.findByGeolocationCity(city)).thenReturn(geolocations);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        List<GeolocationResponseDto> result = geolocationService.getByCity(city);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(geolocationRepository).findByGeolocationCity(city);
    }

    @Test
    void shouldReturnGeolocationsByState() {
        String state = "SP";
        List<Geolocation> geolocations = List.of(geolocation);

        when(geolocationRepository.findByGeolocationState(state)).thenReturn(geolocations);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        List<GeolocationResponseDto> result = geolocationService.getByState(state);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(geolocationRepository).findByGeolocationState(state);
    }

    @Test
    void shouldReturnGeolocationsByLatitudeBetween() {
        BigDecimal minLat = new BigDecimal("-24.0000");
        BigDecimal maxLat = new BigDecimal("-23.0000");
        List<Geolocation> geolocations = List.of(geolocation);

        when(geolocationRepository.findByGeolocationLatBetween(minLat, maxLat)).thenReturn(geolocations);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        List<GeolocationResponseDto> result = geolocationService.getByLatitudeBetween(minLat, maxLat);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(geolocationRepository).findByGeolocationLatBetween(minLat, maxLat);
    }

    @Test
    void shouldReturnGeolocationsByLongitudeBetween() {
        BigDecimal minLng = new BigDecimal("-47.0000");
        BigDecimal maxLng = new BigDecimal("-46.0000");
        List<Geolocation> geolocations = List.of(geolocation);

        when(geolocationRepository.findByGeolocationLngBetween(minLng, maxLng)).thenReturn(geolocations);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        List<GeolocationResponseDto> result = geolocationService.getByLongitudeBetween(minLng, maxLng);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(geolocationRepository).findByGeolocationLngBetween(minLng, maxLng);
    }

    @Test
    void shouldReturnGeolocationsWithinRadius() {
        Double radiusKm = 10.0;
        List<Geolocation> geolocations = List.of(geolocation);

        when(geolocationRepository.findGeolocationsWithinRadius(latitude, longitude, radiusKm)).thenReturn(geolocations);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        List<GeolocationResponseDto> result = geolocationService.getLocationsWithinRadius(latitude, longitude, radiusKm);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).geolocationZipCodePrefix()).isEqualTo(responseDto.geolocationZipCodePrefix());
        assertThat(result.get(0).distanceKm()).isNotNull();
        verify(geolocationRepository).findGeolocationsWithinRadius(latitude, longitude, radiusKm);
    }

    @Test
    void shouldCountGeolocationsByState() {
        Object[] spResult = {"SP", 5L};
        Object[] rjResult = {"RJ", 3L};
        List<Object[]> countResults = List.of(spResult, rjResult);

        when(geolocationRepository.countGeolocationsByState()).thenReturn(countResults);

        Map<String, Long> result = geolocationService.countGeolocationsByState();

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(2);
        assertThat(result.get("SP")).isEqualTo(5L);
        assertThat(result.get("RJ")).isEqualTo(3L);
        verify(geolocationRepository).countGeolocationsByState();
    }

    @Test
    void shouldReturnCitiesByState() {
        String state = "SP";
        List<String> cities = List.of("São Paulo", "Campinas", "Santos");

        when(geolocationRepository.findCitiesByState(state)).thenReturn(cities);

        List<String> result = geolocationService.getCitiesByState(state);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(3);
        assertThat(result).contains("São Paulo", "Campinas", "Santos");
        verify(geolocationRepository).findCitiesByState(state);
    }

    @Test
    void shouldCreateGeolocationSuccessfully() {
        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.empty());
        when(geolocationMapper.toEntity(requestDto)).thenReturn(geolocation);
        when(geolocationRepository.save(geolocation)).thenReturn(geolocation);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        GeolocationResponseDto result = geolocationService.create(requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(geolocationRepository).findById(geolocationId);
        verify(geolocationMapper).toEntity(requestDto);
        verify(geolocationRepository).save(geolocation);
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenCreatingExistingGeolocation() {
        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.of(geolocation));

        assertThrows(IllegalStateException.class, () -> geolocationService.create(requestDto));
        verify(geolocationRepository).findById(geolocationId);
        verify(geolocationMapper, never()).toEntity(any());
        verify(geolocationRepository, never()).save(any());
    }

    @Test
    void shouldUpdateGeolocationWhenPrimaryKeyUnchanged() {
        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.of(geolocation));
        when(geolocationRepository.save(geolocation)).thenReturn(geolocation);
        when(geolocationMapper.toDto(geolocation)).thenReturn(responseDto);

        GeolocationResponseDto result = geolocationService.update(zipCodePrefix, latitude, longitude, requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(geolocationRepository).findById(geolocationId);
        verify(geolocationMapper).updateEntityFromDto(requestDto, geolocation);
        verify(geolocationRepository).save(geolocation);
        verify(geolocationRepository, never()).delete(any());
    }

    @Test
    void shouldUpdateGeolocationWhenPrimaryKeyChanged() {
        GeolocationRequestDto updatedRequest = new GeolocationRequestDto(
                "04567",
                latitude,
                longitude,
                "São Paulo",
                "SP"
        );

        GeolocationId newId = new GeolocationId("04567", latitude, longitude);

        Geolocation newGeolocation = Geolocation.builder()
                .geolocationZipCodePrefix("04567")
                .geolocationLat(latitude)
                .geolocationLng(longitude)
                .geolocationCity("São Paulo")
                .geolocationState("SP")
                .build();

        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.of(geolocation));
        when(geolocationRepository.findById(newId)).thenReturn(Optional.empty());
        when(geolocationMapper.toEntity(updatedRequest)).thenReturn(newGeolocation);
        when(geolocationRepository.save(newGeolocation)).thenReturn(newGeolocation);
        when(geolocationMapper.toDto(newGeolocation)).thenReturn(responseDto);

        GeolocationResponseDto result = geolocationService.update(zipCodePrefix, latitude, longitude, updatedRequest);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(geolocationRepository).findById(geolocationId);
        verify(geolocationRepository).findById(newId);
        verify(geolocationRepository).delete(geolocation);
        verify(geolocationMapper).toEntity(updatedRequest);
        verify(geolocationRepository).save(newGeolocation);
        verify(geolocationMapper, never()).updateEntityFromDto(any(), any());
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingNonExistentGeolocation() {
        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                geolocationService.update(zipCodePrefix, latitude, longitude, requestDto));
        verify(geolocationRepository).findById(geolocationId);
        verify(geolocationMapper, never()).updateEntityFromDto(any(), any());
        verify(geolocationRepository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenUpdatingPrimaryKeyToExistingKey() {
        GeolocationRequestDto updatedRequest = new GeolocationRequestDto(
                "04567",
                latitude,
                longitude,
                "São Paulo",
                "SP"
        );

        GeolocationId newId = new GeolocationId("04567", latitude, longitude);

        when(geolocationRepository.findById(geolocationId)).thenReturn(Optional.of(geolocation));
        when(geolocationRepository.findById(newId)).thenReturn(Optional.of(geolocation));

        assertThrows(IllegalStateException.class, () ->
                geolocationService.update(zipCodePrefix, latitude, longitude, updatedRequest));
        verify(geolocationRepository).findById(geolocationId);
        verify(geolocationRepository).findById(newId);
        verify(geolocationRepository, never()).delete(any());
        verify(geolocationRepository, never()).save(any());
    }

    @Test
    void shouldDeleteGeolocationSuccessfully() {
        when(geolocationRepository.existsById(geolocationId)).thenReturn(true);

        geolocationService.delete(zipCodePrefix, latitude, longitude);

        verify(geolocationRepository).existsById(geolocationId);
        verify(geolocationRepository).deleteById(geolocationId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingNonExistentGeolocation() {
        when(geolocationRepository.existsById(geolocationId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
                geolocationService.delete(zipCodePrefix, latitude, longitude));
        verify(geolocationRepository).existsById(geolocationId);
        verify(geolocationRepository, never()).deleteById(any());
    }
}
