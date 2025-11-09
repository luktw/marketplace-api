package com.marketplace.repository;

import com.marketplace.entity.Geolocation;
import com.marketplace.entity.Geolocation.GeolocationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface GeolocationRepository extends JpaRepository<Geolocation, GeolocationId> {
    
    // Find geolocations by zip code prefix
    List<Geolocation> findByGeolocationZipCodePrefix(String zipCodePrefix);
    
    // Find geolocations by city
    List<Geolocation> findByGeolocationCity(String city);
    
    // Find geolocations by state
    List<Geolocation> findByGeolocationState(String state);
    
    // Find geolocations within a latitude range
    List<Geolocation> findByGeolocationLatBetween(BigDecimal minLat, BigDecimal maxLat);
    
    // Find geolocations within a longitude range
    List<Geolocation> findByGeolocationLngBetween(BigDecimal minLng, BigDecimal maxLng);
    
    // Custom query to find geolocations within a radius of a point (using Haversine formula)
    @Query(value = "SELECT g.* FROM geolocation g " +
            "WHERE (6371 * acos(cos(radians(:lat)) * cos(radians(g.geolocation_lat)) * " +
            "cos(radians(g.geolocation_lng) - radians(:lng)) + " +
            "sin(radians(:lat)) * sin(radians(g.geolocation_lat)))) < :radiusKm", 
            nativeQuery = true)
    List<Geolocation> findGeolocationsWithinRadius(
            @Param("lat") BigDecimal latitude, 
            @Param("lng") BigDecimal longitude, 
            @Param("radiusKm") Double radiusKm);
    
    // Count geolocations by state
    @Query("SELECT g.geolocationState, COUNT(g) FROM Geolocation g GROUP BY g.geolocationState")
    List<Object[]> countGeolocationsByState();
    
    // Find cities in a state
    @Query("SELECT DISTINCT g.geolocationCity FROM Geolocation g WHERE g.geolocationState = :state")
    List<String> findCitiesByState(@Param("state") String state);
} 