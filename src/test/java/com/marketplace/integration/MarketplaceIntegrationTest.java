package com.marketplace.integration;

import com.marketplace.entity.Customer;
import com.marketplace.entity.Order;
import com.marketplace.entity.OrderItem;
import com.marketplace.entity.Product;
import com.marketplace.entity.Seller;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.repository.OrderItemRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.ProductCategoryTranslationRepository;
import com.marketplace.repository.ProductRepository;
import com.marketplace.repository.SellerRepository;
import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive integration tests for the Marketplace application
 * Tests complete scenarios involving multiple entities and repositories
 */
@DataJpaTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Marketplace Integration Tests")
class MarketplaceIntegrationTest {

    private final CustomerRepository customerRepository;
    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductCategoryTranslationRepository productCategoryTranslationRepository;

    MarketplaceIntegrationTest(
            @Autowired CustomerRepository customerRepository,
            @Autowired SellerRepository sellerRepository,
            @Autowired ProductRepository productRepository,
            @Autowired OrderRepository orderRepository,
            @Autowired OrderItemRepository orderItemRepository,
            @Autowired ProductCategoryTranslationRepository productCategoryTranslationRepository) {
        this.customerRepository = customerRepository;
        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productCategoryTranslationRepository = productCategoryTranslationRepository;
    }

    /**
     * Helper method to create necessary category translations
     * This is required due to foreign key constraint between products and category translations
     */
    private void createCategoryTranslations(String... categories) {
        for (String category : categories) {
            if (!productCategoryTranslationRepository.existsByProductCategoryName(category)) {
                productCategoryTranslationRepository.save(
                    TestDataBuilder.categoryTranslation(category, category).build()
                );
            }
        }
    }

    @Nested
    @DisplayName("Complete Order Workflow Tests")
    class CompleteOrderWorkflowTests {

        @Test
        @DisplayName("Should handle complete e-commerce order scenario")
        void shouldHandleCompleteECommerceOrderScenario() {
            // Given - Create a complete marketplace scenario
            // 0. Create necessary category translations
            createCategoryTranslations("Electronics", "Books");
            
            // 1. Create Customer
            Customer customer = customerRepository.save(
                TestDataBuilder.defaultCustomer()
                    .customerCity("São Paulo")
                    .customerState("SP")
                    .customerZipCodePrefix("01000")
                    .build()
            );

            // 2. Create Seller
            Seller seller = sellerRepository.save(
                TestDataBuilder.defaultSeller()
                    .sellerCity("Rio de Janeiro")
                    .sellerState("RJ")
                    .sellerZipCodePrefix("20000")
                    .build()
            );

            // 3. Create Products
            Product product1 = productRepository.save(
                TestDataBuilder.defaultProduct()
                    .productCategoryName("Electronics")
                    .productWeightG(500)
                    .build()
            );

            Product product2 = productRepository.save(
                TestDataBuilder.defaultProduct()
                    .productCategoryName("Books")
                    .productWeightG(200)
                    .build()
            );

            // 4. Create Order
            Order order = orderRepository.save(
                TestDataBuilder.defaultOrder(customer)
                    .orderStatus("PENDING")
                    .orderPurchaseTimestamp(LocalDateTime.now())
                    .build()
            );

            // 5. Create Order Items
            orderItemRepository.save(
                TestDataBuilder.defaultOrderItem(order, product1.getProductId(), seller.getSellerId())
                    .orderItemId(1)
                    .price(new BigDecimal("299.99"))
                    .freightValue(new BigDecimal("25.00"))
                    .build()
            );

            orderItemRepository.save(
                TestDataBuilder.defaultOrderItem(order, product2.getProductId(), seller.getSellerId())
                    .orderItemId(2)
                    .price(new BigDecimal("49.99"))
                    .freightValue(new BigDecimal("10.00"))
                    .build()
            );

            // When - Query the complete scenario
            Customer foundCustomer = customerRepository.findById(customer.getCustomerId()).orElseThrow();
            Seller foundSeller = sellerRepository.findById(seller.getSellerId()).orElseThrow();
            Order foundOrder = orderRepository.findById(order.getOrderId()).orElseThrow();
            List<OrderItem> foundOrderItems = orderItemRepository.findByOrderId(order.getOrderId());
            
            // Then - Verify complete integration
            assertThat(foundCustomer).isNotNull();
            assertThat(foundCustomer.getCustomerCity()).isEqualTo("São Paulo");
            assertThat(foundCustomer.getCustomerState()).isEqualTo("SP");

            assertThat(foundSeller).isNotNull();
            assertThat(foundSeller.getSellerCity()).isEqualTo("Rio de Janeiro");
            assertThat(foundSeller.getSellerState()).isEqualTo("RJ");

            assertThat(foundOrder).isNotNull();
            assertThat(foundOrder.getCustomer().getCustomerId()).isEqualTo(customer.getCustomerId());
            assertThat(foundOrder.getOrderStatus()).isEqualTo("PENDING");

            assertThat(foundOrderItems).hasSize(2);
            assertThat(foundOrderItems).extracting(OrderItem::getOrderItemId)
                    .containsExactlyInAnyOrder(1, 2);

            // Calculate total order value
            BigDecimal totalValue = foundOrderItems.stream()
                    .map(item -> item.getPrice().add(item.getFreightValue()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            assertThat(totalValue).isEqualByComparingTo(new BigDecimal("384.98"));
        }

        @Test
        @DisplayName("Should handle multi-seller order scenario")
        void shouldHandleMultiSellerOrderScenario() {
            // Given - Multiple sellers scenario
            // Create necessary category translations
            createCategoryTranslations("Electronics", "Home & Garden");
            
            Customer customer = customerRepository.save(TestDataBuilder.defaultCustomer().build());
            
            Seller seller1 = sellerRepository.save(
                TestDataBuilder.sellerWithLocation("São Paulo", "SP", "01000").build()
            );
            
            Seller seller2 = sellerRepository.save(
                TestDataBuilder.sellerWithLocation("Belo Horizonte", "MG", "30000").build()
            );

            Product product1 = productRepository.save(
                TestDataBuilder.productWithCategory("Electronics").build()
            );
            
            Product product2 = productRepository.save(
                TestDataBuilder.productWithCategory("Home & Garden").build()
            );

            Order order = orderRepository.save(
                TestDataBuilder.defaultOrder(customer).build()
            );

            // When - Create items from different sellers
            orderItemRepository.save(
                TestDataBuilder.defaultOrderItem(order, product1.getProductId(), seller1.getSellerId())
                    .orderItemId(1)
                    .price(new BigDecimal("150.00"))
                    .build()
            );

            orderItemRepository.save(
                TestDataBuilder.defaultOrderItem(order, product2.getProductId(), seller2.getSellerId())
                    .orderItemId(2)
                    .price(new BigDecimal("75.00"))
                    .build()
            );

            // Then - Verify multi-seller order
            List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getOrderId());
            assertThat(orderItems).hasSize(2);
            assertThat(orderItems).extracting(OrderItem::getSellerId)
                    .containsExactlyInAnyOrder(seller1.getSellerId(), seller2.getSellerId());

            // Verify sellers can be found with orders
            List<Seller> sellersWithOrders = sellerRepository.findSellersWithOrders();
            assertThat(sellersWithOrders).hasSize(2);
            assertThat(sellersWithOrders).extracting(Seller::getSellerId)
                    .containsExactlyInAnyOrder(seller1.getSellerId(), seller2.getSellerId());
        }
    }

    @Nested
    @DisplayName("Geographic Distribution Tests")
    class GeographicDistributionTests {

        @Test
        @DisplayName("Should handle customers and sellers across Brazilian states")
        void shouldHandleCustomersAndSellersAcrossBrazilianStates() {
            // Given - Create customers and sellers across different states
            String[] states = {"SP", "RJ", "MG", "RS", "PR", "BA", "GO", "CE"};
            String[][] cities = {
                {"São Paulo", "SP"}, {"Rio de Janeiro", "RJ"}, {"Belo Horizonte", "MG"},
                {"Porto Alegre", "RS"}, {"Curitiba", "PR"}, {"Salvador", "BA"},
                {"Goiânia", "GO"}, {"Fortaleza", "CE"}
            };

            // Create customers in different states
            for (String[] cityState : cities) {
                customerRepository.save(
                    TestDataBuilder.customerWithLocation(cityState[0], cityState[1], "12345").build()
                );
                sellerRepository.save(
                    TestDataBuilder.sellerWithLocation(cityState[0], cityState[1], "12345").build()
                );
            }

            // When - Query by states
            for (String state : states) {
                List<Customer> customersInState = customerRepository.findByCustomerState(state);
                List<Seller> sellersInState = sellerRepository.findBySellerState(state);

                // Then
                assertThat(customersInState).hasSize(1);
                assertThat(sellersInState).hasSize(1);
                assertThat(customersInState.get(0).getCustomerState()).isEqualTo(state);
                assertThat(sellersInState.get(0).getSellerState()).isEqualTo(state);
            }

            // Verify total counts
            List<Customer> allCustomers = customerRepository.findAll();
            List<Seller> allSellers = sellerRepository.findAll();
            assertThat(allCustomers).hasSize(8);
            assertThat(allSellers).hasSize(8);
        }

        @Test
        @DisplayName("Should handle product distribution by categories")
        void shouldHandleProductDistributionByCategories() {
            // Given - Create products in different categories
            String[] categories = {"Electronics", "Books", "Home & Garden", "Sports", "Fashion"};
            
            // Create necessary category translations
            createCategoryTranslations(categories);
            
            for (String category : categories) {
                // Create 3 products per category
                for (int i = 1; i <= 3; i++) {
                    productRepository.save(
                        TestDataBuilder.productWithCategory(category)
                            .productWeightG(100 * i)
                            .build()
                    );
                }
            }

            // When - Query by categories
            for (String category : categories) {
                List<Product> productsInCategory = productRepository.findByProductCategoryName(category);

                // Then
                assertThat(productsInCategory).hasSize(3);
                assertThat(productsInCategory).allMatch(p -> p.getProductCategoryName().equals(category));
            }

            // Verify distinct categories
            List<String> allCategories = productRepository.findAllCategories();
            assertThat(allCategories).hasSize(5);
            assertThat(allCategories).containsExactlyInAnyOrderElementsOf(List.of(categories));
        }
    }

    @Nested
    @DisplayName("Business Logic Integration Tests")
    class BusinessLogicIntegrationTests {

        @Test
        @DisplayName("Should handle complex order with multiple products and payments")
        void shouldHandleComplexOrderWithMultipleProductsAndPayments() {
            // Given - Complex business scenario
            // Create necessary category translations
            createCategoryTranslations("Books", "Electronics");
            
            Customer customer = customerRepository.save(TestDataBuilder.defaultCustomer().build());
            Seller seller = sellerRepository.save(TestDataBuilder.defaultSeller().build());
            
            // Multiple products with different weights and dimensions
            Product lightProduct = productRepository.save(
                TestDataBuilder.productWithDimensions(100, 10, 5, 8)
                    .productCategoryName("Books")
                    .build()
            );
            
            Product heavyProduct = productRepository.save(
                TestDataBuilder.productWithDimensions(5000, 50, 30, 40)
                    .productCategoryName("Electronics")
                    .build()
            );

                            Order order = orderRepository.save(
                    TestDataBuilder.defaultOrder(customer)
                        .orderStatus("PROCESSING")
                        .build()
                );

            // When - Create order items with different characteristics
            orderItemRepository.save(
                TestDataBuilder.defaultOrderItem(order, lightProduct.getProductId(), seller.getSellerId())
                    .orderItemId(1)
                    .price(new BigDecimal("29.99"))
                    .freightValue(new BigDecimal("5.00"))
                    .build()
            );

            orderItemRepository.save(
                TestDataBuilder.defaultOrderItem(order, heavyProduct.getProductId(), seller.getSellerId())
                    .orderItemId(2)
                    .price(new BigDecimal("599.99"))
                    .freightValue(new BigDecimal("50.00"))
                    .build()
            );

            // Then - Verify complex business logic
            List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getOrderId());
            assertThat(orderItems).hasSize(2);

            // Calculate shipping costs based on weight
            BigDecimal totalShipping = orderItems.stream()
                    .map(OrderItem::getFreightValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            assertThat(totalShipping).isEqualByComparingTo(new BigDecimal("55.00"));

            // Verify products have correct dimensions
            List<Product> productsWithDimensions = productRepository.findProductsWithCompleteDimensions();
            assertThat(productsWithDimensions).hasSize(2);

            // Find products by weight range
            List<Product> lightProducts = productRepository.findByWeightRange(0, 1000);
            List<Product> heavyProducts = productRepository.findByWeightRange(1000, 10000);
            assertThat(lightProducts).hasSize(1);
            assertThat(heavyProducts).hasSize(1);
        }

        @Test
        @DisplayName("Should demonstrate repository query performance")
        void shouldDemonstrateRepositoryQueryPerformance() {
            // Given - Large dataset
            // Create necessary category translations for performance test
            createCategoryTranslations("Category1", "Category2", "Category3", "Category4", "Category5");
            
            Customer customer = customerRepository.save(TestDataBuilder.defaultCustomer().build());
            Seller seller = sellerRepository.save(TestDataBuilder.defaultSeller().build());

            // Create multiple orders and items
            for (int orderNum = 1; orderNum <= 10; orderNum++) {
                                    Order order = orderRepository.save(
                        TestDataBuilder.defaultOrder(customer)
                            .orderStatus("COMPLETED")
                            .build()
                    );

                for (int itemNum = 1; itemNum <= 5; itemNum++) {
                    Product product = productRepository.save(
                        TestDataBuilder.defaultProduct()
                            .productCategoryName("Category" + itemNum)
                            .build()
                    );

                    orderItemRepository.save(
                        TestDataBuilder.defaultOrderItem(order, product.getProductId(), seller.getSellerId())
                            .orderItemId(itemNum)
                            .price(new BigDecimal("10.00").multiply(BigDecimal.valueOf(itemNum)))
                            .build()
                    );
                }
            }

            // When - Perform complex queries
            List<Customer> customersWithOrders = customerRepository.findCustomersWithOrders();
            List<Seller> sellersWithOrders = sellerRepository.findSellersWithOrders();
            List<Order> completedOrders = orderRepository.findByOrderStatus("COMPLETED");

            // Then - Verify performance and results
            assertThat(customersWithOrders).hasSize(1);
            assertThat(sellersWithOrders).hasSize(1);
            assertThat(completedOrders).hasSize(10);

            // Verify item count
            long totalItems = orderItemRepository.count();
            assertThat(totalItems).isEqualTo(50); // 10 orders * 5 items each
        }
    }
} 