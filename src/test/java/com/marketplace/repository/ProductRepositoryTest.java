package com.marketplace.repository;

import com.marketplace.entity.Product;
import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for ProductRepository
 * Tests custom queries for product filtering and categorization
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Product Repository Tests")
class ProductRepositoryTest {

    private final ProductRepository productRepository;
    private final ProductCategoryTranslationRepository translationRepository;

    ProductRepositoryTest(
            @Autowired ProductRepository productRepository,
            @Autowired ProductCategoryTranslationRepository translationRepository) {
        this.productRepository = productRepository;
        this.translationRepository = translationRepository;
    }

    @BeforeEach
    void setUp() {
        // Ensure required category translations exist
        translationRepository.save(
            TestDataBuilder.categoryTranslation("Electronics", "Electronics").build()
        );
        translationRepository.save(
            TestDataBuilder.categoryTranslation("Books", "Books").build()
        );
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find products by category name")
        void shouldFindProductsByCategoryName() {
            // Given
            Product p1 = productRepository.save(TestDataBuilder.defaultProduct().build());
            Product p2 = productRepository.save(TestDataBuilder.defaultProduct().build());
            productRepository.save(TestDataBuilder.productWithCategory("Books").build());

            // When
            List<Product> electronics = productRepository.findByProductCategoryName("Electronics");

            // Then
            assertThat(electronics).hasSize(2);
            assertThat(electronics).extracting(Product::getProductId)
                    .containsExactlyInAnyOrder(p1.getProductId(), p2.getProductId());
        }

        @Test
        @DisplayName("Should find products by weight range")
        void shouldFindProductsByWeightRange() {
            // Given
            productRepository.save(TestDataBuilder.defaultProduct().productWeightG(100).build());
            productRepository.save(TestDataBuilder.defaultProduct().productWeightG(1000).build());
            productRepository.save(TestDataBuilder.defaultProduct().productWeightG(5000).build());

            // When
            List<Product> mediumWeight = productRepository.findByProductWeightGBetween(200, 2000);

            // Then
            assertThat(mediumWeight).hasSize(1);
            assertThat(mediumWeight.get(0).getProductWeightG()).isBetween(200, 2000);
        }

        @Test
        @DisplayName("Should find products by length range")
        void shouldFindProductsByLengthRange() {
            // Given
            productRepository.save(TestDataBuilder.productWithDimensions(500, 10, 10, 10).build());
            productRepository.save(TestDataBuilder.productWithDimensions(500, 30, 10, 10).build());
            productRepository.save(TestDataBuilder.productWithDimensions(500, 60, 10, 10).build());

            // When
            List<Product> lengthRange = productRepository.findByProductLengthCmBetween(15, 45);

            // Then
            assertThat(lengthRange).hasSize(1);
            assertThat(lengthRange.get(0).getProductLengthCm()).isBetween(15, 45);
        }

        @Test
        @DisplayName("Should find products with photos greater than quantity")
        void shouldFindProductsWithPhotosGreaterThanQuantity() {
            // Given
            productRepository.save(TestDataBuilder.defaultProduct().productPhotosQty(1).build());
            productRepository.save(TestDataBuilder.defaultProduct().productPhotosQty(5).build());
            productRepository.save(TestDataBuilder.defaultProduct().productPhotosQty(10).build());

            // When
            List<Product> photoProducts = productRepository.findByProductPhotosQtyGreaterThan(4);

            // Then
            assertThat(photoProducts).hasSize(2);
            assertThat(photoProducts).allMatch(p -> p.getProductPhotosQty() > 4);
        }

        @Test
        @DisplayName("Should find products by category custom query")
        void shouldFindProductsByCategoryCustomQuery() {
            // Given
            productRepository.save(TestDataBuilder.productWithCategory("Books").build());
            productRepository.save(TestDataBuilder.productWithCategory("Books").build());
            productRepository.save(TestDataBuilder.productWithCategory("Electronics").build());

            // When
            List<Product> bookProducts = productRepository.findByCategory("Books");

            // Then
            assertThat(bookProducts).hasSize(2);
            assertThat(bookProducts).allMatch(p -> p.getProductCategoryName().equals("Books"));
        }
    }
}
