package com.marketplace.entity;

import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Seller entity
 * Tests entity behavior, validation, and business logic
 */
@DisplayName("Seller Entity Tests")
class SellerTest {

    @Nested
    @DisplayName("Entity Behavior Tests")
    class EntityBehaviorTests {

        @Test
        @DisplayName("Should support equals and hashCode")
        void shouldSupportEqualsAndHashCode() {
            // Given
            UUID id = UUID.randomUUID();

            Seller seller1 = Seller.builder()
                    .sellerId(id)
                    .sellerCity("São Paulo")
                    .sellerState("SP")
                    .build();

            Seller seller2 = Seller.builder()
                    .sellerId(id)
                    .sellerCity("São Paulo")
                    .sellerState("SP")
                    .build();

            // Then
            assertThat(seller1).isEqualTo(seller2);
            assertThat(seller1.hashCode()).isEqualTo(seller2.hashCode());
        }

        @Test
        @DisplayName("Should support toString")
        void shouldSupportToString() {
            // Given
            Seller seller = TestDataBuilder.defaultSeller()
                    .sellerCity("Belo Horizonte")
                    .sellerState("MG")
                    .build();

            // When
            String toString = seller.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("Seller");
            assertThat(toString).contains("Belo Horizonte");
            assertThat(toString).contains("MG");
        }

        @Test
        @DisplayName("Should handle null values gracefully")
        void shouldHandleNullValues() {
            // When
            Seller seller = Seller.builder()
                    .sellerCity(null)
                    .sellerState(null)
                    .sellerZipCodePrefix(null)
                    .build();

            // Then
            assertThat(seller).isNotNull();
            assertThat(seller.getSellerCity()).isNull();
            assertThat(seller.getSellerState()).isNull();
            assertThat(seller.getSellerZipCodePrefix()).isNull();
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should validate Brazilian state codes")
        void shouldValidateBrazilianStateCodes() {
            // Given valid Brazilian state codes
            String[] validStates = {"AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"};

            for (String state : validStates) {
                // When
                Seller seller = TestDataBuilder.defaultSeller()
                        .sellerState(state)
                        .build();

                // Then
                assertThat(seller.getSellerState()).isEqualTo(state);
                assertThat(seller.getSellerState()).hasSize(2);
            }
        }

        @Test
        @DisplayName("Should handle zip code prefix format")
        void shouldHandleZipCodePrefixFormat() {
            // Given
            String[] validZipPrefixes = {"01000", "20000", "30000", "40000", "50000"};

            for (String zip : validZipPrefixes) {
                // When
                Seller seller = TestDataBuilder.defaultSeller()
                        .sellerZipCodePrefix(zip)
                        .build();

                // Then
                assertThat(seller.getSellerZipCodePrefix()).isEqualTo(zip);
                assertThat(seller.getSellerZipCodePrefix()).hasSize(5);
            }
        }

        @Test
        @DisplayName("Should create seller for different regions")
        void shouldCreateSellerForDifferentRegions() {
            // Given test data for different Brazilian regions
            Seller[] sellers = {
                TestDataBuilder.sellerWithLocation("São Paulo", "SP", "01000").build(),      // Southeast
                TestDataBuilder.sellerWithLocation("Rio de Janeiro", "RJ", "20000").build(), // Southeast
                TestDataBuilder.sellerWithLocation("Salvador", "BA", "40000").build(),       // Northeast
                TestDataBuilder.sellerWithLocation("Fortaleza", "CE", "60000").build(),      // Northeast
                TestDataBuilder.sellerWithLocation("Porto Alegre", "RS", "90000").build(),   // South
                TestDataBuilder.sellerWithLocation("Brasília", "DF", "70000").build(),       // Center-West
                TestDataBuilder.sellerWithLocation("Manaus", "AM", "69000").build()          // North
            };

            // Then
            for (Seller seller : sellers) {
                assertThat(seller).isNotNull();
                assertThat(seller.getSellerCity()).isNotBlank();
                assertThat(seller.getSellerState()).hasSize(2);
                assertThat(seller.getSellerZipCodePrefix()).hasSize(5);
            }
        }
    }
}
