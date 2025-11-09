package com.marketplace.util;

import com.marketplace.entity.Customer;
import com.marketplace.entity.Order;
import com.marketplace.entity.OrderItem;
import com.marketplace.entity.OrderPayment;
import com.marketplace.entity.OrderReview;
import com.marketplace.entity.Product;
import com.marketplace.entity.ProductCategoryTranslation;
import com.marketplace.entity.Seller;
import com.marketplace.entity.LeadQualified;
import com.marketplace.entity.LeadClosed;
import com.marketplace.entity.Geolocation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Test data builder utility class following the Builder pattern
 * for creating test entities with realistic and consistent data.
 * 
 * Follows SOLID principles:
 * - Single Responsibility: Each method builds one type of entity
 * - Open/Closed: Easy to extend with new builders
 * - Interface Segregation: Separate builders for different entities
 */
public class TestDataBuilder {
    
    // Customer builders
    public static Customer.CustomerBuilder defaultCustomer() {
        return Customer.builder()
                .customerUniqueId(UUID.randomUUID().toString())
                .customerCity("São Paulo")
                .customerState("SP")
                .customerZipCodePrefix("01000");
    }
    
    public static Customer.CustomerBuilder customerWithLocation(String city, String state, String zipCode) {
        return defaultCustomer()
                .customerCity(city)
                .customerState(state)
                .customerZipCodePrefix(zipCode);
    }
    
    // Seller builders
    public static Seller.SellerBuilder defaultSeller() {
        return Seller.builder()
                .sellerCity("Rio de Janeiro")
                .sellerState("RJ")
                .sellerZipCodePrefix("20000");
    }
    
    public static Seller.SellerBuilder sellerWithLocation(String city, String state, String zipCode) {
        return defaultSeller()
                .sellerCity(city)
                .sellerState(state)
                .sellerZipCodePrefix(zipCode);
    }
    
    // Product builders
    public static Product.ProductBuilder defaultProduct() {
        return Product.builder()
                .productCategoryName("Electronics")
                .productWeightG(500)
                .productLengthCm(20)
                .productHeightCm(5)
                .productWidthCm(15)
                .productPhotosQty(3);
    }
    
    public static Product.ProductBuilder productWithCategory(String categoryName) {
        return defaultProduct()
                .productCategoryName(categoryName);
    }
    
    public static Product.ProductBuilder productWithDimensions(int weight, int length, int height, int width) {
        return defaultProduct()
                .productWeightG(weight)
                .productLengthCm(length)
                .productHeightCm(height)
                .productWidthCm(width);
    }
    
    // Order builders
    public static Order.OrderBuilder defaultOrder(Customer customer) {
        return Order.builder()
                .customer(customer)
                .orderStatus("PENDING")
                .orderPurchaseTimestamp(LocalDateTime.now())
                .orderApprovedAt(LocalDateTime.now().plusHours(1))
                .orderEstimatedDeliveryDate(LocalDateTime.now().plusDays(7));
    }
    
    public static Order.OrderBuilder orderWithStatus(Customer customer, String status) {
        return defaultOrder(customer)
                .orderStatus(status);
    }
    
    public static Order.OrderBuilder completedOrder(Customer customer) {
        LocalDateTime now = LocalDateTime.now();
        return defaultOrder(customer)
                .orderStatus("DELIVERED")
                .orderApprovedAt(now.minusDays(5))
                .orderDeliveredCarrierDate(now.minusDays(2))
                .orderDeliveredCustomerDate(now.minusDays(1));
    }
    
    // OrderItem builders
    public static OrderItem.OrderItemBuilder defaultOrderItem(UUID orderId, UUID productId, UUID sellerId) {
        return OrderItem.builder()
                .orderId(orderId)
                .productId(productId)
                .sellerId(sellerId)
                .orderItemId(1)
                .price(new BigDecimal("99.99"))
                .freightValue(new BigDecimal("15.50"))
                .shippingLimitDate(LocalDateTime.now().plusDays(3));
    }

    public static OrderItem.OrderItemBuilder defaultOrderItem(Order order, UUID productId, UUID sellerId) {
        return OrderItem.builder()
                .order(order)
                .orderId(order.getOrderId())
                .productId(productId)
                .sellerId(sellerId)
                .orderItemId(1)
                .price(new BigDecimal("99.99"))
                .freightValue(new BigDecimal("15.50"))
                .shippingLimitDate(LocalDateTime.now().plusDays(3));
    }

    public static OrderItem.OrderItemBuilder orderItemWithPrice(UUID orderId, UUID productId, UUID sellerId, BigDecimal price) {
        return defaultOrderItem(orderId, productId, sellerId)
                .price(price);
    }
    
    // OrderPayment builders
    public static OrderPayment.OrderPaymentBuilder defaultOrderPayment(UUID orderId) {
        return OrderPayment.builder()
                .orderId(orderId)
                .paymentSequential(1)
                .paymentType("CREDIT_CARD")
                .paymentInstallments(1)
                .paymentValue(new BigDecimal("115.49"));
    }

    public static OrderPayment.OrderPaymentBuilder defaultOrderPayment(Order order) {
        return OrderPayment.builder()
                .order(order)
                .orderId(order.getOrderId())
                .paymentSequential(1)
                .paymentType("CREDIT_CARD")
                .paymentInstallments(1)
                .paymentValue(new BigDecimal("115.49"));
    }

    public static OrderPayment.OrderPaymentBuilder paymentWithInstallments(UUID orderId, String paymentType, int installments) {
        return defaultOrderPayment(orderId)
                .paymentType(paymentType)
                .paymentInstallments(installments);
    }
    
    // OrderReview builders  
    public static OrderReview.OrderReviewBuilder defaultOrderReview(UUID orderId) {
        return OrderReview.builder()
                .orderId(orderId)
                .reviewScore(5)
                .reviewCommentTitle("Great Product!")
                .reviewCommentMessage("Excellent quality and fast delivery")
                .reviewCreationDate(LocalDateTime.now())
                .reviewAnswerTimestamp(LocalDateTime.now().plusDays(1));
    }
    
    public static OrderReview.OrderReviewBuilder reviewWithScore(UUID orderId, int score) {
        return defaultOrderReview(orderId)
                .reviewScore(score);
    }
    
    // ProductCategoryTranslation builders
    public static ProductCategoryTranslation.ProductCategoryTranslationBuilder defaultCategoryTranslation() {
        return ProductCategoryTranslation.builder()
                .productCategoryName("Electronics")
                .productCategoryNameEnglish("Electronics");
    }
    
    public static ProductCategoryTranslation.ProductCategoryTranslationBuilder categoryTranslation(String name, String englishName) {
        return ProductCategoryTranslation.builder()
                .productCategoryName(name)
                .productCategoryNameEnglish(englishName);
    }
    
    // LeadQualified builders
    public static LeadQualified.LeadQualifiedBuilder defaultLeadQualified() {
        return LeadQualified.builder()
                .firstContactDate(LocalDateTime.now().minusDays(30))
                .landingPageId("landing_page_001")
                .origin("organic_search");
    }
    
    // LeadClosed builders
    public static LeadClosed.LeadClosedBuilder defaultLeadClosed(UUID sellerId) {
        return LeadClosed.builder()
                .sellerId(sellerId)
                .sdrId("SDR001")
                .srId("SR001")
                .wonDate(LocalDateTime.now().minusDays(10))
                .businessSegment("technology")
                .leadType("online")
                .leadBehaviourProfile("customer")
                .businessType("b2b")
                .hasCompany(true)
                .hasGtin(false)
                .averageStock(500)
                .declaredProductCatalogSize(100)
                .declaredMonthlyRevenue(new BigDecimal("60000.00"));
    }
    
    // Geolocation builders
    public static Geolocation.GeolocationBuilder defaultGeolocation() {
        return Geolocation.builder()
                .geolocationZipCodePrefix("01000")
                .geolocationLat(new BigDecimal("-23.5505"))
                .geolocationLng(new BigDecimal("-46.6333"))
                .geolocationCity("São Paulo")
                .geolocationState("SP");
    }
    
    public static Geolocation.GeolocationBuilder geolocationForZipCode(String zipCode, String city, String state) {
        return Geolocation.builder()
                .geolocationZipCodePrefix(zipCode)
                .geolocationCity(city)
                .geolocationState(state)
                .geolocationLat(new BigDecimal("-23.0000"))
                .geolocationLng(new BigDecimal("-46.0000"));
    }
    
    // Utility methods for common test scenarios
    public static Customer createAndSaveCustomer() {
        return defaultCustomer().build();
    }
    
    public static Seller createAndSaveSeller() {
        return defaultSeller().build();
    }
    
    public static Product createAndSaveProduct() {
        return defaultProduct().build();
    }
    
    /**
     * Creates a complete order scenario for integration testing
     * with related customer, seller, product, and order components.
     */
    public static class CompleteOrderScenario {
        public final Customer customer;
        public final Seller seller;
        public final Product product;
        public final Order order;
        public final OrderItem orderItem;
        public final OrderPayment orderPayment;
        public final ProductCategoryTranslation categoryTranslation;

        public CompleteOrderScenario() {
            this.customer = defaultCustomer().build();
            this.seller = defaultSeller().build();
            this.categoryTranslation = defaultCategoryTranslation().build();
            this.product = defaultProduct().build();
            this.order = defaultOrder(customer).build();
            this.orderItem = defaultOrderItem(order, product.getProductId(), seller.getSellerId()).build();
            this.orderPayment = defaultOrderPayment(order).build();
        }
    }
}
