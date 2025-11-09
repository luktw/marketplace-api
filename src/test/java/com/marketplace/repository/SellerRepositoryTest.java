package com.marketplace.repository;

import com.marketplace.entity.Seller;
import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for SellerRepository
 * Tests custom queries and data access patterns
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Seller Repository Tests")
class SellerRepositoryTest {

    private final SellerRepository sellerRepository;

    private Seller testSeller;

    SellerRepositoryTest(@Autowired SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    @BeforeEach
    void setUp() {
        testSeller = TestDataBuilder.defaultSeller()
                .sellerCity("São Paulo")
                .sellerState("SP")
                .sellerZipCodePrefix("01000")
                .build();
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find sellers by city")
        void shouldFindSellersByCity() {
            // Given
            Seller seller1 = sellerRepository.save(testSeller);
            Seller seller2 = sellerRepository.save(
                TestDataBuilder.sellerWithLocation("São Paulo", "SP", "01100").build()
            );
            sellerRepository.save(
                TestDataBuilder.sellerWithLocation("Rio de Janeiro", "RJ", "20000").build()
            );

            // When
            List<Seller> saoPauloSellers = sellerRepository.findBySellerCity("São Paulo");

            // Then
            assertThat(saoPauloSellers).hasSize(2);
            assertThat(saoPauloSellers).extracting(Seller::getSellerId)
                    .containsExactlyInAnyOrder(seller1.getSellerId(), seller2.getSellerId());
            assertThat(saoPauloSellers).allMatch(s -> s.getSellerCity().equals("São Paulo"));
        }

        @Test
        @DisplayName("Should find sellers by state")
        void shouldFindSellersByState() {
            // Given
            Seller seller1 = sellerRepository.save(testSeller);
            Seller seller2 = sellerRepository.save(
                TestDataBuilder.sellerWithLocation("Campinas", "SP", "13000").build()
            );
            sellerRepository.save(
                TestDataBuilder.sellerWithLocation("Rio de Janeiro", "RJ", "20000").build()
            );

            // When
            List<Seller> spSellers = sellerRepository.findBySellerState("SP");

            // Then
            assertThat(spSellers).hasSize(2);
            assertThat(spSellers).extracting(Seller::getSellerId)
                    .containsExactlyInAnyOrder(seller1.getSellerId(), seller2.getSellerId());
            assertThat(spSellers).allMatch(s -> s.getSellerState().equals("SP"));
        }

        @Test
        @DisplayName("Should find sellers by zip code prefix")
        void shouldFindSellersByZipCodePrefix() {
            // Given
            sellerRepository.save(testSeller);
            sellerRepository.save(
                TestDataBuilder.sellerWithLocation("São Paulo", "SP", "01000").build()
            );
            sellerRepository.save(
                TestDataBuilder.sellerWithLocation("Rio de Janeiro", "RJ", "20000").build()
            );

            // When
            List<Seller> samePrefixSellers = sellerRepository.findBySellerZipCodePrefix("01000");

            // Then
            assertThat(samePrefixSellers).hasSize(2);
            assertThat(samePrefixSellers).allMatch(s -> s.getSellerZipCodePrefix().equals("01000"));
        }

        @Test
        @DisplayName("Should return empty list when no sellers match criteria")
        void shouldReturnEmptyListWhenNoSellersMatchCriteria() {
            // Given
            sellerRepository.save(testSeller);

            // When
            List<Seller> nonExistentCity = sellerRepository.findBySellerCity("NonExistentCity");
            List<Seller> nonExistentState = sellerRepository.findBySellerState("XX");
            List<Seller> nonExistentZip = sellerRepository.findBySellerZipCodePrefix("99999");

            // Then
            assertThat(nonExistentCity).isEmpty();
            assertThat(nonExistentState).isEmpty();
            assertThat(nonExistentZip).isEmpty();
        }
    }

    @Nested
    @DisplayName("Query Performance Tests")
    class QueryPerformanceTests {

        @Test
        @DisplayName("Should handle large number of sellers")
        void shouldHandleLargeNumberOfSellers() {
            // Given - create 100 sellers
            for (int i = 0; i < 100; i++) {
                Seller seller = TestDataBuilder.defaultSeller()
                        .sellerCity("City" + i)
                        .sellerState(i % 2 == 0 ? "SP" : "RJ")
                        .sellerZipCodePrefix(String.format("%05d", i))
                        .build();
                sellerRepository.save(seller);
            }

            // When
            List<Seller> allSellers = sellerRepository.findAll();
            List<Seller> spSellers = sellerRepository.findBySellerState("SP");

            // Then
            assertThat(allSellers).hasSize(100);
            assertThat(spSellers).hasSize(50);
        }
    }

    @Nested
    @DisplayName("Data Validation Tests")
    class DataValidationTests {

        @Test
        @DisplayName("Should handle null fields gracefully")
        void shouldHandleNullFieldsGracefully() {
            // Given
            Seller seller = Seller.builder()
                    .sellerCity(null)
                    .sellerState(null)
                    .sellerZipCodePrefix(null)
                    .build();

            // When
            Seller savedSeller = sellerRepository.save(seller);

            // Then
            assertThat(savedSeller).isNotNull();
            assertThat(savedSeller.getSellerId()).isNotNull();
            assertThat(savedSeller.getSellerCity()).isNull();
            assertThat(savedSeller.getSellerState()).isNull();
            assertThat(savedSeller.getSellerZipCodePrefix()).isNull();
        }

        @Test
        @DisplayName("Should handle special characters in city names")
        void shouldHandleSpecialCharacters() {
            // Given
            Seller seller = TestDataBuilder.defaultSeller()
                    .sellerCity("São José dos Campos")
                    .sellerState("SP")
                    .sellerZipCodePrefix("12345")
                    .build();

            // When
            Seller savedSeller = sellerRepository.save(seller);

            // Then
            assertThat(savedSeller).isNotNull();
            assertThat(savedSeller.getSellerCity()).isEqualTo("São José dos Campos");

            // Should be able to find by special characters
            List<Seller> foundSellers = sellerRepository.findBySellerCity("São José dos Campos");
            assertThat(foundSellers).hasSize(1);
            assertThat(foundSellers.get(0).getSellerId()).isEqualTo(savedSeller.getSellerId());
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should support Brazilian geographic data")
        void shouldSupportBrazilianGeographicData() {
            // Given Brazilian cities and states
            String[][] brazilianLocations = {
                {"São Paulo", "SP", "01000"},
                {"Rio de Janeiro", "RJ", "20000"},
                {"Belo Horizonte", "MG", "30000"},
                {"Salvador", "BA", "40000"},
                {"Fortaleza", "CE", "60000"},
                {"Brasília", "DF", "70000"},
                {"Curitiba", "PR", "80000"},
                {"Recife", "PE", "50000"},
                {"Porto Alegre", "RS", "90000"},
                {"Manaus", "AM", "69000"}
            };

            // When
            for (String[] location : brazilianLocations) {
                Seller seller = TestDataBuilder.sellerWithLocation(location[0], location[1], location[2]).build();
                Seller savedSeller = sellerRepository.save(seller);

                // Then
                assertThat(savedSeller).isNotNull();
                assertThat(savedSeller.getSellerCity()).isEqualTo(location[0]);
                assertThat(savedSeller.getSellerState()).isEqualTo(location[1]);
                assertThat(savedSeller.getSellerZipCodePrefix()).isEqualTo(location[2]);
            }

            // Verify all saved
            List<Seller> allSellers = sellerRepository.findAll();
            assertThat(allSellers).hasSize(10);
        }

        @Test
        @DisplayName("Should support seller segmentation by location")
        void shouldSupportSellerSegmentationByLocation() {
            // Given sellers in different regions
            sellerRepository.save(TestDataBuilder.sellerWithLocation("São Paulo", "SP", "01000").build());
            sellerRepository.save(TestDataBuilder.sellerWithLocation("Campinas", "SP", "13000").build());
            sellerRepository.save(TestDataBuilder.sellerWithLocation("Rio de Janeiro", "RJ", "20000").build());
            sellerRepository.save(TestDataBuilder.sellerWithLocation("Niterói", "RJ", "24000").build());

            // When - segment by state
            List<Seller> spSellers = sellerRepository.findBySellerState("SP");
            List<Seller> rjSellers = sellerRepository.findBySellerState("RJ");

            // Then
            assertThat(spSellers).hasSize(2);
            assertThat(rjSellers).hasSize(2);
            assertThat(spSellers).allMatch(s -> s.getSellerState().equals("SP"));
            assertThat(rjSellers).allMatch(s -> s.getSellerState().equals("RJ"));
        }
    }
}
