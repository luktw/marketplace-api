package com.marketplace.entity;

import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Customer entity
 * Tests entity behavior, validation, and business logic
 */
@DisplayName("Customer Entity Tests")
class CustomerTest {

    @Nested
    @DisplayName("Entity Creation Tests")
    class EntityCreationTests {

        @Test
        @DisplayName("Should create customer with builder pattern")
        void shouldCreateCustomerWithBuilder() {
            // Given
            String uniqueId = UUID.randomUUID().toString();
            
            // When
            Customer customer = TestDataBuilder.defaultCustomer()
                    .customerUniqueId(uniqueId)
                    .customerCity("São Paulo")
                    .customerState("SP")
                    .customerZipCodePrefix("01000")
                    .build();

            // Then
            assertThat(customer).isNotNull();
            assertThat(customer.getCustomerUniqueId()).isEqualTo(uniqueId);
            assertThat(customer.getCustomerCity()).isEqualTo("São Paulo");
            assertThat(customer.getCustomerState()).isEqualTo("SP");
            assertThat(customer.getCustomerZipCodePrefix()).isEqualTo("01000");
        }

        @Test
        @DisplayName("Should create customer with all fields")
        void shouldCreateCustomerWithAllFields() {
            // Given
            String uniqueId = UUID.randomUUID().toString();
            
            // When
            Customer customer = Customer.builder()
                    .customerId(UUID.randomUUID())
                    .customerUniqueId(uniqueId)
                    .customerCity("Rio de Janeiro")
                    .customerState("RJ")
                    .customerZipCodePrefix("20000")
                    .build();

            // Then
            assertThat(customer.getCustomerId()).isNotNull();
            assertThat(customer.getCustomerUniqueId()).isEqualTo(uniqueId);
            assertThat(customer.getCustomerCity()).isEqualTo("Rio de Janeiro");
            assertThat(customer.getCustomerState()).isEqualTo("RJ");
            assertThat(customer.getCustomerZipCodePrefix()).isEqualTo("20000");
        }

        @Test
        @DisplayName("Should create customer with minimal required fields")
        void shouldCreateCustomerWithMinimalFields() {
            // When
            Customer customer = Customer.builder()
                    .customerUniqueId(UUID.randomUUID().toString())
                    .build();

            // Then
            assertThat(customer).isNotNull();
            assertThat(customer.getCustomerUniqueId()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Entity Behavior Tests")
    class EntityBehaviorTests {

        @Test
        @DisplayName("Should have consistent equals and hashCode")
        void shouldHaveConsistentEqualsAndHashCode() {
            // Given
            UUID id = UUID.randomUUID();
            String uniqueId = UUID.randomUUID().toString();

            Customer customer1 = Customer.builder()
                    .customerId(id)
                    .customerUniqueId(uniqueId)
                    .customerCity("São Paulo")
                    .customerState("SP")
                    .build();

            Customer customer2 = Customer.builder()
                    .customerId(id)
                    .customerUniqueId(uniqueId)
                    .customerCity("São Paulo")
                    .customerState("SP")
                    .build();

            // Then
            assertThat(customer1).isEqualTo(customer2);
            assertThat(customer1.hashCode()).isEqualTo(customer2.hashCode());
        }

        @Test
        @DisplayName("Should handle null optional values")
        void shouldHandleNullOptionalValues() {
            // When
            Customer customer = Customer.builder()
                    .customerUniqueId(UUID.randomUUID().toString())
                    .customerCity(null)
                    .customerState(null)
                    .customerZipCodePrefix(null)
                    .build();

            // Then
            assertThat(customer).isNotNull();
            assertThat(customer.getCustomerCity()).isNull();
            assertThat(customer.getCustomerState()).isNull();
            assertThat(customer.getCustomerZipCodePrefix()).isNull();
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
                Customer customer = TestDataBuilder.defaultCustomer()
                        .customerState(state)
                        .build();

                // Then
                assertThat(customer.getCustomerState()).isEqualTo(state);
                assertThat(customer.getCustomerState()).hasSize(2);
            }
        }

        @Test
        @DisplayName("Should handle zip code prefix format")
        void shouldHandleZipCodePrefixFormat() {
            // Given
            String[] validZipPrefixes = {"01000", "20000", "30000", "40000", "50000"};
            
            for (String zip : validZipPrefixes) {
                // When
                Customer customer = TestDataBuilder.defaultCustomer()
                        .customerZipCodePrefix(zip)
                        .build();

                // Then
                assertThat(customer.getCustomerZipCodePrefix()).isEqualTo(zip);
                assertThat(customer.getCustomerZipCodePrefix()).hasSize(5);
            }
        }

        @Test
        @DisplayName("Should create customer for different regions")
        void shouldCreateCustomerForDifferentRegions() {
            // Given test data for different Brazilian regions
            Customer[] customers = {
                TestDataBuilder.customerWithLocation("São Paulo", "SP", "01000").build(),      // Southeast
                TestDataBuilder.customerWithLocation("Rio de Janeiro", "RJ", "20000").build(), // Southeast
                TestDataBuilder.customerWithLocation("Salvador", "BA", "40000").build(),       // Northeast
                TestDataBuilder.customerWithLocation("Fortaleza", "CE", "60000").build(),      // Northeast
                TestDataBuilder.customerWithLocation("Porto Alegre", "RS", "90000").build(),   // South
                TestDataBuilder.customerWithLocation("Brasília", "DF", "70000").build(),       // Center-West
                TestDataBuilder.customerWithLocation("Manaus", "AM", "69000").build()          // North
            };

            // Then
            for (Customer customer : customers) {
                assertThat(customer).isNotNull();
                assertThat(customer.getCustomerCity()).isNotBlank();
                assertThat(customer.getCustomerState()).isNotBlank();
                assertThat(customer.getCustomerZipCodePrefix()).isNotBlank();
                assertThat(customer.getCustomerState()).hasSize(2);
                assertThat(customer.getCustomerZipCodePrefix()).hasSize(5);
            }
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle special characters in city names")
        void shouldHandleSpecialCharactersInCityNames() {
            // Given - Brazilian cities with special characters
            Customer customer = Customer.builder()
                    .customerUniqueId(UUID.randomUUID().toString())
                    .customerCity("São José dos Campos")
                    .customerState("SP")
                    .customerZipCodePrefix("12000")
                    .build();

            // Then
            assertThat(customer).isNotNull();
            assertThat(customer.getCustomerCity()).contains("ã", "é");
        }

        @Test
        @DisplayName("Should handle long city names")
        void shouldHandleLongCityNames() {
            // Given - One of Brazil's longest city names
            String longCityName = "Presidente Epitácio";

            Customer customer = Customer.builder()
                    .customerUniqueId(UUID.randomUUID().toString())
                    .customerCity(longCityName)
                    .customerState("SP")
                    .customerZipCodePrefix("19470")
                    .build();

            // Then
            assertThat(customer).isNotNull();
            assertThat(customer.getCustomerCity()).isEqualTo(longCityName);
        }
    }
}
