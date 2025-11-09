package com.marketplace.repository;

import com.marketplace.entity.Customer;
import com.marketplace.entity.Order;
import com.marketplace.entity.Product;
import com.marketplace.entity.ProductCategoryTranslation;
import com.marketplace.entity.Seller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class DatabaseIntegrationTest {

    private final TestEntityManager entityManager;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;
    private final ProductCategoryTranslationRepository productCategoryTranslationRepository;

    DatabaseIntegrationTest(
            @Autowired TestEntityManager entityManager,
            @Autowired CustomerRepository customerRepository,
            @Autowired OrderRepository orderRepository,
            @Autowired ProductRepository productRepository,
            @Autowired SellerRepository sellerRepository,
            @Autowired ProductCategoryTranslationRepository productCategoryTranslationRepository) {
        this.entityManager = entityManager;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
        this.productCategoryTranslationRepository = productCategoryTranslationRepository;
    }

    @Test
    void testCustomerRepository() {
        // Given
        UUID customerUniqueId = UUID.randomUUID();
        
        Customer customer = Customer.builder()
                .customerUniqueId(customerUniqueId.toString())
                .customerCity("São Paulo")
                .customerState("SP")
                .customerZipCodePrefix("01000")
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertThat(savedCustomer.getCustomerId()).isNotNull();
        assertThat(savedCustomer.getCustomerUniqueId()).isEqualTo(customerUniqueId.toString());
        assertThat(savedCustomer.getCustomerCity()).isEqualTo("São Paulo");
        assertThat(savedCustomer.getCustomerState()).isEqualTo("SP");

        // Test custom queries
        Optional<Customer> foundCustomer = customerRepository.findByCustomerUniqueId(customerUniqueId.toString());
        assertThat(foundCustomer).isPresent();

        List<Customer> spCustomers = customerRepository.findByCustomerState("SP");
        assertThat(spCustomers).hasSize(1);
    }

    @Test
    void testOrderRepository() {
        // Given - first create a customer
        Customer customer = Customer.builder()
                .customerUniqueId(UUID.randomUUID().toString())
                .customerCity("Rio de Janeiro")
                .customerState("RJ")
                .customerZipCodePrefix("20000")
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        Order order = Order.builder()
                .customer(savedCustomer)
                .orderStatus("PENDING")
                .orderPurchaseTimestamp(LocalDateTime.now())
                .orderApprovedAt(LocalDateTime.now().plusHours(1))
                .build();

        // When
        Order savedOrder = orderRepository.save(order);

        // Then
        assertThat(savedOrder.getOrderId()).isNotNull();
        assertThat(savedOrder.getCustomer().getCustomerId()).isEqualTo(savedCustomer.getCustomerId());
        assertThat(savedOrder.getOrderStatus()).isEqualTo("PENDING");

        // Test custom queries
        List<Order> customerOrders = orderRepository.findByCustomerId(savedCustomer.getCustomerId());
        assertThat(customerOrders).hasSize(1);

        List<Order> pendingOrders = orderRepository.findByOrderStatus("PENDING");
        assertThat(pendingOrders).hasSize(1);
    }

    @Test
    void testProductRepository() {
        // Given - first create the required category translation
        ProductCategoryTranslation booksCategory = ProductCategoryTranslation.builder()
                .productCategoryName("Books")
                .productCategoryNameEnglish("Books")
                .build();
        productCategoryTranslationRepository.save(booksCategory);

        Product product = Product.builder()
                .productCategoryName("Books")
                .productWeightG(500)
                .productLengthCm(20)
                .productHeightCm(15)
                .productWidthCm(10)
                .productPhotosQty(3)
                .build();

        // When
        Product savedProduct = productRepository.save(product);

        // Then
        assertThat(savedProduct.getProductId()).isNotNull();
        assertThat(savedProduct.getProductCategoryName()).isEqualTo("Books");
        assertThat(savedProduct.getProductWeightG()).isEqualTo(500);
        assertThat(savedProduct.getProductLengthCm()).isEqualTo(20);

        // Test custom queries
        List<Product> bookProducts = productRepository.findByProductCategoryName("Books");
        assertThat(bookProducts).hasSize(1);

        List<Product> weightRangeProducts = productRepository.findByProductWeightGBetween(400, 600);
        assertThat(weightRangeProducts).hasSize(1);

        List<Product> lengthRangeProducts = productRepository.findByProductLengthCmBetween(15, 25);
        assertThat(lengthRangeProducts).hasSize(1);

        List<Product> photoProducts = productRepository.findByProductPhotosQtyGreaterThan(2);
        assertThat(photoProducts).hasSize(1);
    }

    @Test
    void testSellerRepository() {
        // Given
        Seller seller = Seller.builder()
                .sellerCity("São Paulo")
                .sellerState("SP")
                .sellerZipCodePrefix("01000")
                .build();

        // When
        Seller savedSeller = sellerRepository.save(seller);

        // Then
        assertThat(savedSeller.getSellerId()).isNotNull();
        assertThat(savedSeller.getSellerCity()).isEqualTo("São Paulo");
        assertThat(savedSeller.getSellerState()).isEqualTo("SP");

        // Test custom queries
        List<Seller> spSellers = sellerRepository.findBySellerState("SP");
        assertThat(spSellers).hasSize(1);

        List<Seller> spCitySellers = sellerRepository.findBySellerCity("São Paulo");
        assertThat(spCitySellers).hasSize(1);
    }

    @Test
    void testDatabaseConnectivity() {
        // Test basic database connectivity
        assertThat(entityManager).isNotNull();
        
        // Test that we can persist and retrieve data
        Customer testCustomer = Customer.builder()
                .customerUniqueId(UUID.randomUUID().toString())
                .customerCity("Test City")
                .customerState("TC")
                .customerZipCodePrefix("12345")
                .build();

        entityManager.persistAndFlush(testCustomer);
        
        Optional<Customer> retrievedCustomer = customerRepository.findById(testCustomer.getCustomerId());
        assertThat(retrievedCustomer).isPresent();
        assertThat(retrievedCustomer.get().getCustomerUniqueId()).isEqualTo(testCustomer.getCustomerUniqueId());
    }

    @Test
    void testRepositoryRelationships() {
        // Test that we can create related entities correctly
        
        // Create customer
        Customer customer = Customer.builder()
                .customerUniqueId(UUID.randomUUID().toString())
                .customerCity("Belo Horizonte")
                .customerState("MG")
                .customerZipCodePrefix("30000")
                .build();
        customerRepository.save(customer);

        // Create seller
        Seller seller = Seller.builder()
                .sellerCity("Campinas")
                .sellerState("SP")
                .sellerZipCodePrefix("13000")
                .build();
        sellerRepository.save(seller);

        // Create required category translation for Books
        ProductCategoryTranslation booksCategory = ProductCategoryTranslation.builder()
                .productCategoryName("Books")
                .productCategoryNameEnglish("Books")
                .build();
        productCategoryTranslationRepository.save(booksCategory);

        // Create product
        Product product = Product.builder()
                .productCategoryName("Books")
                .productWeightG(300)
                .productLengthCm(25)
                .productHeightCm(2)
                .productWidthCm(18)
                .build();
        productRepository.save(product);

        // Create order
        Order order = Order.builder()
                .customer(customer)
                .orderStatus("CONFIRMED")
                .orderPurchaseTimestamp(LocalDateTime.now())
                .build();
        orderRepository.save(order);

        // Verify relationships work
        List<Order> customerOrders = orderRepository.findByCustomerId(customer.getCustomerId());
        assertThat(customerOrders).hasSize(1);
        assertThat(customerOrders.get(0).getOrderStatus()).isEqualTo("CONFIRMED");

        List<Product> bookProducts = productRepository.findByProductCategoryName("Books");
        assertThat(bookProducts).hasSize(1);
        assertThat(bookProducts.get(0).getProductWeightG()).isEqualTo(300);
    }
}
