package com.marketplace.entity;

import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Geolocation entity
 * Tests entity behavior, validation, and business logic
 */
@DisplayName("Geolocation Entity Tests")
class GeolocationTest {

    @Nested
    @DisplayName("Entity Behavior Tests")
    class EntityBehaviorTests {

        @Test
        @DisplayName("Should support equals and hashCode")
        void shouldSupportEqualsAndHashCode() {
            // Given
            Geolocation geolocation1 = TestDataBuilder.defaultGeolocation()
                    .geolocationZipCodePrefix("01000")
                    .geolocationCity("São Paulo")
                    .build();

            Geolocation geolocation2 = TestDataBuilder.defaultGeolocation()
                    .geolocationZipCodePrefix("01000")
                    .geolocationCity("São Paulo")
                    .build();

            // Then
            assertThat(geolocation1).isEqualTo(geolocation2);
            assertThat(geolocation1.hashCode()).isEqualTo(geolocation2.hashCode());
        }

        @Test
        @DisplayName("Should support toString")
        void shouldSupportToString() {
            // Given
            Geolocation geolocation = TestDataBuilder.defaultGeolocation()
                    .geolocationCity("Brasília")
                    .geolocationState("DF")
                    .build();

            // When
            String toString = geolocation.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("Geolocation");
            assertThat(toString).contains("Brasília");
            assertThat(toString).contains("DF");
        }

        @Test
        @DisplayName("Should handle null values gracefully")
        void shouldHandleNullValues() {
            // When
            Geolocation geolocation = Geolocation.builder()
                    .geolocationZipCodePrefix("99999")
                    .geolocationLat(null)
                    .geolocationLng(null)
                    .geolocationCity(null)
                    .geolocationState(null)
                    .build();

            // Then
            assertThat(geolocation).isNotNull();
            assertThat(geolocation.getGeolocationLat()).isNull();
            assertThat(geolocation.getGeolocationLng()).isNull();
            assertThat(geolocation.getGeolocationCity()).isNull();
            assertThat(geolocation.getGeolocationState()).isNull();
        }
    }

    @Nested
    @DisplayName("Geographic Coordinate Tests")
    class GeographicCoordinateTests {

        @Test
        @DisplayName("Should handle valid Brazilian coordinates")
        void shouldHandleValidBrazilianCoordinates() {
            // Given coordinates for major Brazilian cities
            String[][] cityCoordinates = {
                {"São Paulo", "SP", "-23.5505", "-46.6333"},
                {"Rio de Janeiro", "RJ", "-22.9068", "-43.1729"},
                {"Brasília", "DF", "-15.7942", "-47.8822"},
                {"Salvador", "BA", "-12.9714", "-38.5014"},
                {"Fortaleza", "CE", "-3.7172", "-38.5433"},
                {"Belo Horizonte", "MG", "-19.9167", "-43.9345"},
                {"Curitiba", "PR", "-25.4284", "-49.2733"},
                {"Manaus", "AM", "-3.1190", "-60.0217"},
                {"Recife", "PE", "-8.0476", "-34.8770"},
                {"Porto Alegre", "RS", "-30.0346", "-51.2177"}
            };

            for (String[] cityData : cityCoordinates) {
                // When
                Geolocation geolocation = TestDataBuilder.defaultGeolocation()
                        .geolocationCity(cityData[0])
                        .geolocationState(cityData[1])
                        .geolocationLat(new BigDecimal(cityData[2]))
                        .geolocationLng(new BigDecimal(cityData[3]))
                        .build();

                // Then
                assertThat(geolocation.getGeolocationCity()).isEqualTo(cityData[0]);
                assertThat(geolocation.getGeolocationState()).isEqualTo(cityData[1]);
                assertThat(geolocation.getGeolocationLat()).isEqualByComparingTo(new BigDecimal(cityData[2]));
                assertThat(geolocation.getGeolocationLng()).isEqualByComparingTo(new BigDecimal(cityData[3]));
            }
        }

        @Test
        @DisplayName("Should handle high precision coordinates")
        void shouldHandleHighPrecisionCoordinates() {
            // Given
            BigDecimal highPrecisionLat = new BigDecimal("-23.550520123456789");
            BigDecimal highPrecisionLng = new BigDecimal("-46.633308987654321");

            // When
            Geolocation geolocation = TestDataBuilder.defaultGeolocation()
                    .geolocationLat(highPrecisionLat)
                    .geolocationLng(highPrecisionLng)
                    .build();

            // Then
            assertThat(geolocation.getGeolocationLat()).isEqualByComparingTo(highPrecisionLat);
            assertThat(geolocation.getGeolocationLng()).isEqualByComparingTo(highPrecisionLng);
        }

        @Test
        @DisplayName("Should handle zero coordinates")
        void shouldHandleZeroCoordinates() {
            // When
            Geolocation geolocation = TestDataBuilder.defaultGeolocation()
                    .geolocationLat(BigDecimal.ZERO)
                    .geolocationLng(BigDecimal.ZERO)
                    .build();

            // Then
            assertThat(geolocation.getGeolocationLat()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(geolocation.getGeolocationLng()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Should validate latitude and longitude ranges")
        void shouldValidateLatitudeAndLongitudeRanges() {
            // Given valid Brazilian ranges
            BigDecimal northernmostLat = new BigDecimal("5.16");    // Northern Brazil
            BigDecimal southernmostLat = new BigDecimal("-33.75");  // Southern Brazil
            BigDecimal easternmostLng = new BigDecimal("-34.79");   // Eastern Brazil
            BigDecimal westernmostLng = new BigDecimal("-73.99");   // Western Brazil

            // When
            Geolocation northEast = TestDataBuilder.defaultGeolocation()
                    .geolocationLat(northernmostLat)
                    .geolocationLng(easternmostLng)
                    .build();

            Geolocation southWest = TestDataBuilder.defaultGeolocation()
                    .geolocationLat(southernmostLat)
                    .geolocationLng(westernmostLng)
                    .build();

            // Then
            assertThat(northEast.getGeolocationLat()).isEqualByComparingTo(northernmostLat);
            assertThat(northEast.getGeolocationLng()).isEqualByComparingTo(easternmostLng);
            assertThat(southWest.getGeolocationLat()).isEqualByComparingTo(southernmostLat);
            assertThat(southWest.getGeolocationLng()).isEqualByComparingTo(westernmostLng);
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle special characters")
        void shouldHandleSpecialCharacters() {
            // When
            Geolocation geolocation = TestDataBuilder.defaultGeolocation()
                    .geolocationCity("São José do Rio Preto")
                    .geolocationState("SP")
                    .build();

            // Then
            assertThat(geolocation.getGeolocationCity()).isEqualTo("São José do Rio Preto");
            assertThat(geolocation.getGeolocationState()).isEqualTo("SP");
        }

        @Test
        @DisplayName("Should handle very long city names")
        void shouldHandleVeryLongCityNames() {
            // Given
            String longCityName = "São Domingos do Capim com nome muito longo para teste";

            // When
            Geolocation geolocation = TestDataBuilder.defaultGeolocation()
                    .geolocationCity(longCityName)
                    .build();

            // Then
            assertThat(geolocation.getGeolocationCity()).isEqualTo(longCityName);
        }
    }
}
