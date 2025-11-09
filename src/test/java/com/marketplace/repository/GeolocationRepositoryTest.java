package com.marketplace.repository;

import com.marketplace.entity.Geolocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for GeolocationRepository
 * Tests custom queries for geographic data
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Geolocation Repository Tests")
class GeolocationRepositoryTest {

    private final TestEntityManager entityManager;
    private final GeolocationRepository geolocationRepository;

    GeolocationRepositoryTest(
            @Autowired TestEntityManager entityManager,
            @Autowired GeolocationRepository geolocationRepository) {
        this.entityManager = entityManager;
        this.geolocationRepository = geolocationRepository;
    }

    @BeforeEach
    void setUp() {
        // Create sample geolocations for Brazilian cities
        Geolocation geo1 = Geolocation.builder()
                .geolocationZipCodePrefix("01000")
                .geolocationLat(new BigDecimal("-23.5505"))
                .geolocationLng(new BigDecimal("-46.6333"))
                .geolocationCity("São Paulo")
                .geolocationState("SP")
                .build();

        Geolocation geo2 = Geolocation.builder()
                .geolocationZipCodePrefix("20000")
                .geolocationLat(new BigDecimal("-22.9068"))
                .geolocationLng(new BigDecimal("-43.1729"))
                .geolocationCity("Rio de Janeiro")
                .geolocationState("RJ")
                .build();

        Geolocation geo3 = Geolocation.builder()
                .geolocationZipCodePrefix("03000")
                .geolocationLat(new BigDecimal("-23.6000"))
                .geolocationLng(new BigDecimal("-46.7000"))
                .geolocationCity("São Paulo")
                .geolocationState("SP")
                .build();

        entityManager.persist(geo1);
        entityManager.persist(geo2);
        entityManager.persist(geo3);
        entityManager.flush();
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find geolocations by zip code prefix")
        void shouldFindGeolocationsByZipCodePrefix() {
            // When
            List<Geolocation> result = geolocationRepository.findByGeolocationZipCodePrefix("01000");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getGeolocationCity()).isEqualTo("São Paulo");
            assertThat(result.get(0).getGeolocationState()).isEqualTo("SP");
        }

        @Test
        @DisplayName("Should find geolocations by city")
        void shouldFindGeolocationsByCity() {
            // When
            List<Geolocation> result = geolocationRepository.findByGeolocationCity("São Paulo");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getGeolocationState()).isEqualTo("SP");
            assertThat(result.get(1).getGeolocationState()).isEqualTo("SP");
        }

        @Test
        @DisplayName("Should find geolocations by state")
        void shouldFindGeolocationsByState() {
            // When
            List<Geolocation> result = geolocationRepository.findByGeolocationState("SP");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getGeolocationCity()).isEqualTo("São Paulo");
            assertThat(result.get(1).getGeolocationCity()).isEqualTo("São Paulo");
        }

        @Test
        @DisplayName("Should find geolocations by latitude range")
        void shouldFindGeolocationsByLatitudeRange() {
            // When
            List<Geolocation> result = geolocationRepository.findByGeolocationLatBetween(
                    new BigDecimal("-23.7000"), new BigDecimal("-23.5000"));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Should find geolocations by longitude range")
        void shouldFindGeolocationsByLongitudeRange() {
            // When
            List<Geolocation> result = geolocationRepository.findByGeolocationLngBetween(
                    new BigDecimal("-46.8000"), new BigDecimal("-46.6000"));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Should count geolocations by state")
        void shouldCountGeolocationsByState() {
            // When
            List<Object[]> result = geolocationRepository.countGeolocationsByState();

            // Then
            assertThat(result).hasSize(2);

            // Check that we have the right counts for each state
            for (Object[] row : result) {
                String state = (String) row[0];
                Long count = (Long) row[1];

                if ("SP".equals(state)) {
                    assertThat(count).isEqualTo(2L);
                } else if ("RJ".equals(state)) {
                    assertThat(count).isEqualTo(1L);
                }
            }
        }

        @Test
        @DisplayName("Should find distinct cities by state")
        void shouldFindCitiesByState() {
            // When
            List<String> result = geolocationRepository.findCitiesByState("SP");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo("São Paulo");
        }
    }
}
