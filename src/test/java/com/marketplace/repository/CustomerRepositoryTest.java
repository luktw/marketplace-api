package com.marketplace.repository;

import com.marketplace.entity.Customer;
import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for CustomerRepository
 * Tests custom queries and data access patterns
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Customer Repository Tests")
class CustomerRepositoryTest {

    private final CustomerRepository customerRepository;
    private Customer testCustomer;

    CustomerRepositoryTest(@Autowired CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @BeforeEach
    void setUp() {
        testCustomer = TestDataBuilder.defaultCustomer()
                .customerUniqueId(UUID.randomUUID().toString())
                .customerCity("São Paulo")
                .customerState("SP")
                .customerZipCodePrefix("01000")
                .build();
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find customer by unique ID")
        void shouldFindCustomerByUniqueId() {
            // Given
            Customer savedCustomer = customerRepository.save(testCustomer);

            // When
            Optional<Customer> foundCustomer = customerRepository.findByCustomerUniqueId(
                testCustomer.getCustomerUniqueId()
            );

            // Then
            assertThat(foundCustomer).isPresent();
            assertThat(foundCustomer.get().getCustomerId()).isEqualTo(savedCustomer.getCustomerId());
            assertThat(foundCustomer.get().getCustomerUniqueId()).isEqualTo(testCustomer.getCustomerUniqueId());
        }

        @Test
        @DisplayName("Should return empty when unique ID not found")
        void shouldReturnEmptyWhenUniqueIdNotFound() {
            // Given
            String nonExistentUniqueId = UUID.randomUUID().toString();

            // When
            Optional<Customer> customer = customerRepository.findByCustomerUniqueId(nonExistentUniqueId);

            // Then
            assertThat(customer).isNotPresent();
        }

        @Test
        @DisplayName("Should find customers by city")
        void shouldFindCustomersByCity() {
            // Given
            Customer customer1 = customerRepository.save(testCustomer);
            Customer customer2 = customerRepository.save(
                TestDataBuilder.customerWithLocation("São Paulo", "SP", "01100").build()
            );
            customerRepository.save(
                TestDataBuilder.customerWithLocation("Rio de Janeiro", "RJ", "20000").build()
            );

            // When
            List<Customer> saoPauloCustomers = customerRepository.findByCustomerCity("São Paulo");

            // Then
            assertThat(saoPauloCustomers).hasSize(2);
            assertThat(saoPauloCustomers).extracting(Customer::getCustomerId)
                    .containsExactlyInAnyOrder(customer1.getCustomerId(), customer2.getCustomerId());
            assertThat(saoPauloCustomers).allMatch(c -> c.getCustomerCity().equals("São Paulo"));
        }

        @Test
        @DisplayName("Should find customers by state")
        void shouldFindCustomersByState() {
            // Given
            Customer customer1 = customerRepository.save(testCustomer); // SP
            Customer customer2 = customerRepository.save(
                TestDataBuilder.customerWithLocation("Campinas", "SP", "13000").build()
            );
            customerRepository.save(
                TestDataBuilder.customerWithLocation("Rio de Janeiro", "RJ", "20000").build()
            );

            // When
            List<Customer> spCustomers = customerRepository.findByCustomerState("SP");

            // Then
            assertThat(spCustomers).hasSize(2);
            assertThat(spCustomers).extracting(Customer::getCustomerId)
                    .containsExactlyInAnyOrder(customer1.getCustomerId(), customer2.getCustomerId());
            assertThat(spCustomers).allMatch(c -> c.getCustomerState().equals("SP"));
        }

        @Test
        @DisplayName("Should find customers by zip code prefix")
        void shouldFindCustomersByZipCodePrefix() {
            // Given
            Customer customer1 = customerRepository.save(testCustomer); // 01000
            Customer customer2 = customerRepository.save(
                TestDataBuilder.customerWithLocation("São Paulo", "SP", "01000").build()
            );
            customerRepository.save(
                TestDataBuilder.customerWithLocation("Rio de Janeiro", "RJ", "20000").build()
            );

            // When
            List<Customer> zipCodeCustomers = customerRepository.findByCustomerZipCodePrefix("01000");

            // Then
            assertThat(zipCodeCustomers).hasSize(2);
            assertThat(zipCodeCustomers).extracting(Customer::getCustomerId)
                    .containsExactlyInAnyOrder(customer1.getCustomerId(), customer2.getCustomerId());
            assertThat(zipCodeCustomers).allMatch(c -> c.getCustomerZipCodePrefix().equals("01000"));
        }

        @Test
        @DisplayName("Should return empty list when no customers match criteria")
        void shouldReturnEmptyListWhenNoCustomersMatchCriteria() {
            // Given
            customerRepository.save(testCustomer);

            // When
            List<Customer> nonExistentCity = customerRepository.findByCustomerCity("NonExistentCity");
            List<Customer> nonExistentState = customerRepository.findByCustomerState("XX");
            List<Customer> nonExistentZip = customerRepository.findByCustomerZipCodePrefix("99999");

            // Then
            assertThat(nonExistentCity).isEmpty();
            assertThat(nonExistentState).isEmpty();
            assertThat(nonExistentZip).isEmpty();
        }

        @Test
        @DisplayName("Should find customers with orders")
        void shouldFindCustomersWithOrders() {
            // Given - This test would require Order entity setup
            // For now, testing the method returns empty list when no orders exist
            customerRepository.save(testCustomer);

            // When
            List<Customer> customersWithOrders = customerRepository.findCustomersWithOrders();

            // Then
            assertThat(customersWithOrders).isEmpty();
        }
    }

    @Nested
    @DisplayName("Query Performance Tests")
    class QueryPerformanceTests {

        @Test
        @DisplayName("Should handle large number of customers")
        void shouldHandleLargeNumberOfCustomers() {
            // Given - Create multiple customers
            for (int i = 0; i < 100; i++) {
                Customer customer = TestDataBuilder.customerWithLocation(
                    "City" + i,
                    i % 2 == 0 ? "SP" : "RJ",
                    String.format("%05d", i)
                ).build();
                customerRepository.save(customer);
            }

            // When
            List<Customer> allCustomers = customerRepository.findAll();
            List<Customer> spCustomers = customerRepository.findByCustomerState("SP");
            List<Customer> rjCustomers = customerRepository.findByCustomerState("RJ");

            // Then
            assertThat(allCustomers).hasSize(100);
            assertThat(spCustomers).hasSize(50);
            assertThat(rjCustomers).hasSize(50);
        }
    }

    @Nested
    @DisplayName("Data Validation Tests")
    class DataValidationTests {

        @Test
        @DisplayName("Should handle null fields gracefully")
        void shouldHandleNullFieldsGracefully() {
            // Given
            Customer customerWithNulls = Customer.builder()
                    .customerUniqueId(UUID.randomUUID().toString())
                    .customerCity(null)
                    .customerState(null)
                    .customerZipCodePrefix(null)
                    .build();

            // When
            Customer savedCustomer = customerRepository.save(customerWithNulls);

            // Then
            assertThat(savedCustomer.getCustomerId()).isNotNull();
            assertThat(savedCustomer.getCustomerUniqueId()).isNotNull();
            assertThat(savedCustomer.getCustomerCity()).isNull();
            assertThat(savedCustomer.getCustomerState()).isNull();
            assertThat(savedCustomer.getCustomerZipCodePrefix()).isNull();
        }

        @Test
        @DisplayName("Should handle special characters in city names")
        void shouldHandleSpecialCharacters() {
            // Given
            Customer customerWithSpecialChars = Customer.builder()
                    .customerUniqueId(UUID.randomUUID().toString())
                    .customerCity("São Paulo")
                    .customerState("SP")
                    .customerZipCodePrefix("01000")
                    .build();

            // When
            Customer savedCustomer = customerRepository.save(customerWithSpecialChars);

            // Then
            assertThat(savedCustomer.getCustomerCity()).isEqualTo("São Paulo");
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should support Brazilian geographic data")
        void shouldSupportBrazilianGeographicData() {
            // Given - Common Brazilian cities and states
            Object[][] brazilianData = {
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

            for (Object[] data : brazilianData) {
                // When
                Customer customer = TestDataBuilder.customerWithLocation(
                    (String) data[0], (String) data[1], (String) data[2]
                ).build();
                Customer savedCustomer = customerRepository.save(customer);

                // Then
                assertThat(savedCustomer.getCustomerCity()).isEqualTo(data[0]);
                assertThat(savedCustomer.getCustomerState()).isEqualTo(data[1]);
                assertThat(savedCustomer.getCustomerZipCodePrefix()).isEqualTo(data[2]);
            }
        }

        @Test
        @DisplayName("Should support customer segmentation by location")
        void shouldSupportCustomerSegmentationByLocation() {
            // Given - Customers from different regions
            Customer southeastCustomer = customerRepository.save(
                TestDataBuilder.customerWithLocation("São Paulo", "SP", "01000").build()
            );
            Customer southCustomer = customerRepository.save(
                TestDataBuilder.customerWithLocation("Porto Alegre", "RS", "90000").build()
            );
            Customer northeastCustomer = customerRepository.save(
                TestDataBuilder.customerWithLocation("Salvador", "BA", "40000").build()
            );

            // When - Segment by regions
            List<Customer> southeastCustomers = customerRepository.findByCustomerState("SP");
            List<Customer> southCustomers = customerRepository.findByCustomerState("RS");
            List<Customer> northeastCustomers = customerRepository.findByCustomerState("BA");

            // Then
            assertThat(southeastCustomers).hasSize(1);
            assertThat(southCustomers).hasSize(1);
            assertThat(northeastCustomers).hasSize(1);

            assertThat(southeastCustomers.get(0).getCustomerId()).isEqualTo(southeastCustomer.getCustomerId());
            assertThat(southCustomers.get(0).getCustomerId()).isEqualTo(southCustomer.getCustomerId());
            assertThat(northeastCustomers.get(0).getCustomerId()).isEqualTo(northeastCustomer.getCustomerId());
        }
    }
}
