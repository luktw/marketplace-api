package com.marketplace.service.impl;

import com.marketplace.dto.request.GeolocationRequestDto;
import com.marketplace.dto.response.GeolocationResponseDto;
import com.marketplace.entity.Geolocation;
import com.marketplace.entity.Geolocation.GeolocationId;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.GeolocationMapper;
import com.marketplace.repository.GeolocationRepository;
import com.marketplace.service.GeolocationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@Transactional(readOnly = true)
public class GeolocationServiceImpl implements GeolocationService {

    private final GeolocationRepository geolocationRepository;
    private final GeolocationMapper geolocationMapper;

    public GeolocationServiceImpl(GeolocationRepository geolocationRepository, GeolocationMapper geolocationMapper) {
        this.geolocationRepository = geolocationRepository;
        this.geolocationMapper = geolocationMapper;
    }

    @Override
    public Page<GeolocationResponseDto> list(Pageable pageable) {
        return geolocationRepository.findAll(pageable)
                .map(geolocationMapper::toDto);
    }

    @Override
    public Optional<GeolocationResponseDto> getById(String zipCodePrefix, BigDecimal latitude, BigDecimal longitude) {
        GeolocationId id = new GeolocationId(zipCodePrefix, latitude, longitude);
        return geolocationRepository.findById(id)
                .map(geolocationMapper::toDto);
    }

    @Override
    public List<GeolocationResponseDto> getByZipCodePrefix(String zipCodePrefix) {
        return geolocationRepository.findByGeolocationZipCodePrefix(zipCodePrefix).stream()
                .map(geolocationMapper::toDto)
                .toList();
    }

    @Override
    public List<GeolocationResponseDto> getByCity(String city) {
        return geolocationRepository.findByGeolocationCity(city).stream()
                .map(geolocationMapper::toDto)
                .toList();
    }

    @Override
    public List<GeolocationResponseDto> getByState(String state) {
        return geolocationRepository.findByGeolocationState(state).stream()
                .map(geolocationMapper::toDto)
                .toList();
    }

    @Override
    public List<GeolocationResponseDto> getByLatitudeBetween(BigDecimal minLat, BigDecimal maxLat) {
        return geolocationRepository.findByGeolocationLatBetween(minLat, maxLat).stream()
                .map(geolocationMapper::toDto)
                .toList();
    }

    @Override
    public List<GeolocationResponseDto> getByLongitudeBetween(BigDecimal minLng, BigDecimal maxLng) {
        return geolocationRepository.findByGeolocationLngBetween(minLng, maxLng).stream()
                .map(geolocationMapper::toDto)
                .toList();
    }

    @Override
    public List<GeolocationResponseDto> getLocationsWithinRadius(BigDecimal latitude, BigDecimal longitude, Double radiusKm) {
        List<Geolocation> locations = geolocationRepository.findGeolocationsWithinRadius(latitude, longitude, radiusKm);
        
        return locations.stream()
                .map(location -> {
                    GeolocationResponseDto baseDto = geolocationMapper.toDto(location);
                    // Calculate distance using Haversine formula
                    Double distance = calculateDistance(
                            latitude.doubleValue(), 
                            longitude.doubleValue(),
                            location.getGeolocationLat().doubleValue(),
                            location.getGeolocationLng().doubleValue());
                    return new GeolocationResponseDto(
                            baseDto.geolocationZipCodePrefix(),
                            baseDto.geolocationLat(),
                            baseDto.geolocationLng(),
                            baseDto.geolocationCity(),
                            baseDto.geolocationState(),
                            distance
                    );
                })
                .toList();
    }

    @Override
    public Map<String, Long> countGeolocationsByState() {
        List<Object[]> results = geolocationRepository.countGeolocationsByState();
        Map<String, Long> countByState = new HashMap<>();
        
        for (Object[] result : results) {
            String state = (String) result[0];
            Long count = (Long) result[1];
            countByState.put(state, count);
        }
        
        return countByState;
    }

    @Override
    public List<String> getCitiesByState(String state) {
        return geolocationRepository.findCitiesByState(state);
    }

    @Override
    @Transactional
    public GeolocationResponseDto create(GeolocationRequestDto request) {
        // Check if geolocation already exists
        GeolocationId id = new GeolocationId(
                request.geolocationZipCodePrefix(),
                request.geolocationLat(),
                request.geolocationLng());
        
        if (geolocationRepository.findById(id).isPresent()) {
            throw new IllegalStateException("Geolocation already exists with the provided coordinates and zip code");
        }
        
        Geolocation entity = geolocationMapper.toEntity(request);
        Geolocation saved = geolocationRepository.save(entity);
        return geolocationMapper.toDto(saved);
    }

    @Override
    @Transactional
    public GeolocationResponseDto update(String zipCodePrefix, BigDecimal latitude, BigDecimal longitude, GeolocationRequestDto request) {
        GeolocationId id = new GeolocationId(zipCodePrefix, latitude, longitude);
        
        Geolocation entity = geolocationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Geolocation not found with the provided coordinates and zip code"));
        
        // Check if the update would create a duplicate
        if (!request.geolocationZipCodePrefix().equals(zipCodePrefix) ||
            !request.geolocationLat().equals(latitude) ||
            !request.geolocationLng().equals(longitude)) {
            
            GeolocationId newId = new GeolocationId(
                    request.geolocationZipCodePrefix(),
                    request.geolocationLat(),
                    request.geolocationLng());
            
            if (geolocationRepository.findById(newId).isPresent()) {
                throw new IllegalStateException("Cannot update: A geolocation already exists with the new coordinates and zip code");
            }
            
            // For composite key updates, we need to delete the old entity and create a new one
            geolocationRepository.delete(entity);
            Geolocation newEntity = geolocationMapper.toEntity(request);
            Geolocation saved = geolocationRepository.save(newEntity);
            return geolocationMapper.toDto(saved);
        } else {
            // If primary key fields aren't changing, we can do a simple update
            geolocationMapper.updateEntityFromDto(request, entity);
            Geolocation saved = geolocationRepository.save(entity);
            return geolocationMapper.toDto(saved);
        }
    }

    @Override
    @Transactional
    public void delete(String zipCodePrefix, BigDecimal latitude, BigDecimal longitude) {
        GeolocationId id = new GeolocationId(zipCodePrefix, latitude, longitude);
        
        if (!geolocationRepository.existsById(id)) {
            throw new NotFoundException("Geolocation not found with the provided coordinates and zip code");
        }
        
        geolocationRepository.deleteById(id);
    }
    
    // Haversine formula to calculate distance between two points on Earth
    private Double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371; // Radius of the earth in km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }
} 