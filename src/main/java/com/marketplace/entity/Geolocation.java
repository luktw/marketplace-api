package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "geolocation")
@IdClass(Geolocation.GeolocationId.class)
public class Geolocation {
    
    @Id
    @Column(name = "geolocation_zip_code_prefix")
    private String geolocationZipCodePrefix;

    @Id
    @Column(name = "geolocation_lat", precision = 10, scale = 8)
    private BigDecimal geolocationLat;

    @Id
    @Column(name = "geolocation_lng", precision = 11, scale = 8)
    private BigDecimal geolocationLng;

    @Column(name = "geolocation_city")
    private String geolocationCity;

    @Column(name = "geolocation_state")
    private String geolocationState;

    // Composite primary key class
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeolocationId implements Serializable {
        private String geolocationZipCodePrefix;
        private BigDecimal geolocationLat;
        private BigDecimal geolocationLng;
    }
}
