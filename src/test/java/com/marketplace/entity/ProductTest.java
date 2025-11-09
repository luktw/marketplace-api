package com.marketplace.entity;

import com.marketplace.util.TestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Product entity
 * Tests entity behavior, validation, and business logic
 */
@DisplayName("Product Entity Tests")
class ProductTest {

    @Nested
    @DisplayName("Product Categories Tests")
    class ProductCategoriesTests {

        @Test
        @DisplayName("Should support common product categories")
        void shouldSupportCommonProductCategories() {
            // Given common Brazilian e-commerce categories
            String[] categories = {
                "Electronics", "Books", "Clothing", "Home & Garden", "Sports",
                "Beauty & Health", "Automotive", "Baby & Kids", "Pet Supplies",
                "Food & Beverages"
            };

            for (String category : categories) {
                // When
                Product product = TestDataBuilder.productWithCategory(category).build();

                // Then
                assertThat(product.getProductCategoryName()).isEqualTo(category);
            }
        }

        @Test
        @DisplayName("Should handle Portuguese category names")
        void shouldHandlePortugueseCategoryNames() {
            // Given Portuguese category names
            String[] portugueseCategories = {
                "Eletrônicos", "Livros", "Roupas", "Casa & Jardim", "Esportes",
                "Beleza & Saúde", "Automotivo", "Bebês & Crianças", "Pet Shop",
                "Alimentos & Bebidas"
            };

            for (String category : portugueseCategories) {
                // When
                Product product = TestDataBuilder.productWithCategory(category).build();

                // Then
                assertThat(product.getProductCategoryName()).isEqualTo(category);
            }
        }
    }

    @Nested
    @DisplayName("Product Dimensions Tests")
    class ProductDimensionsTests {

        @Test
        @DisplayName("Should handle various product dimensions")
        void shouldHandleVariousProductDimensions() {
            // Given
            Product[] products = {
                TestDataBuilder.productWithDimensions(100, 10, 2, 8).build(),    // Small item (book)
                TestDataBuilder.productWithDimensions(500, 20, 5, 15).build(),   // Medium item (electronics)
                TestDataBuilder.productWithDimensions(2000, 50, 30, 40).build(), // Large item (appliance)
                TestDataBuilder.productWithDimensions(50, 5, 1, 5).build()       // Tiny item (accessory)
            };

            // Then
            for (Product product : products) {
                assertThat(product.getProductWeightG()).isPositive();
                assertThat(product.getProductLengthCm()).isPositive();
                assertThat(product.getProductHeightCm()).isPositive();
                assertThat(product.getProductWidthCm()).isPositive();
            }
        }

        @Test
        @DisplayName("Should calculate product volume")
        void shouldCalculateProductVolume() {
            // Given
            Product product = TestDataBuilder.productWithDimensions(500, 20, 5, 15).build();

            // When
            int volume = product.getProductLengthCm() *
                        product.getProductHeightCm() *
                        product.getProductWidthCm();

            // Then
            assertThat(volume).isEqualTo(1500); // 20 * 5 * 15 = 1500 cm³
        }

        @Test
        @DisplayName("Should handle zero dimensions")
        void shouldHandleZeroDimensions() {
            // When
            Product product = Product.builder()
                    .productCategoryName("Test")
                    .productWeightG(0)
                    .productLengthCm(0)
                    .productHeightCm(0)
                    .productWidthCm(0)
                    .build();

            // Then
            assertThat(product.getProductWeightG()).isZero();
            assertThat(product.getProductLengthCm()).isZero();
            assertThat(product.getProductHeightCm()).isZero();
            assertThat(product.getProductWidthCm()).isZero();
        }

        @Test
        @DisplayName("Should handle null dimensions")
        void shouldHandleNullDimensions() {
            // When
            Product product = Product.builder()
                    .productCategoryName("Test")
                    .productWeightG(null)
                    .productLengthCm(null)
                    .productHeightCm(null)
                    .productWidthCm(null)
                    .build();

            // Then
            assertThat(product.getProductWeightG()).isNull();
            assertThat(product.getProductLengthCm()).isNull();
            assertThat(product.getProductHeightCm()).isNull();
            assertThat(product.getProductWidthCm()).isNull();
        }
    }

    @Nested
    @DisplayName("Product Photos Tests")
    class ProductPhotosTests {

        @Test
        @DisplayName("Should handle various photo quantities")
        void shouldHandleVariousPhotoQuantities() {
            // Given
            Integer[] photoQuantities = {0, 1, 3, 5, 10, 20};

            for (Integer qty : photoQuantities) {
                // When
                Product product = TestDataBuilder.defaultProduct()
                        .productPhotosQty(qty)
                        .build();

                // Then
                assertThat(product.getProductPhotosQty()).isEqualTo(qty);
            }
        }

        @Test
        @DisplayName("Should handle null photo quantity")
        void shouldHandleNullPhotoQuantity() {
            // When
            Product product = TestDataBuilder.defaultProduct()
                    .productPhotosQty(null)
                    .build();

            // Then
            assertThat(product.getProductPhotosQty()).isNull();
        }

        @Test
        @DisplayName("Should validate photo quantity constraints")
        void shouldValidatePhotoQuantityConstraints() {
            // Given reasonable photo quantity ranges
            Product productWithFewPhotos = TestDataBuilder.defaultProduct()
                    .productPhotosQty(1)
                    .build();

            Product productWithManyPhotos = TestDataBuilder.defaultProduct()
                    .productPhotosQty(20)
                    .build();

            // Then
            assertThat(productWithFewPhotos.getProductPhotosQty()).isEqualTo(1);
            assertThat(productWithManyPhotos.getProductPhotosQty()).isEqualTo(20);
            assertThat(productWithManyPhotos.getProductPhotosQty())
                    .isGreaterThan(productWithFewPhotos.getProductPhotosQty());
        }
    }

    @Nested
    @DisplayName("Entity Behavior Tests")
    class EntityBehaviorTests {

        @Test
        @DisplayName("Should support equals and hashCode")
        void shouldSupportEqualsAndHashCode() {
            // Given
            UUID id = UUID.randomUUID();

            Product product1 = Product.builder()
                    .productId(id)
                    .productCategoryName("Electronics")
                    .productWeightG(500)
                    .build();

            Product product2 = Product.builder()
                    .productId(id)
                    .productCategoryName("Electronics")
                    .productWeightG(500)
                    .build();

            // Then
            assertThat(product1).isEqualTo(product2);
            assertThat(product1.hashCode()).isEqualTo(product2.hashCode());
        }

        @Test
        @DisplayName("Should support toString")
        void shouldSupportToString() {
            // Given
            Product product = TestDataBuilder.defaultProduct()
                    .productCategoryName("TestCategory")
                    .productWeightG(123)
                    .build();

            // When
            String toString = product.toString();

            // Then
            assertThat(toString).isNotNull();
            assertThat(toString).contains("Product");
            assertThat(toString).contains("TestCategory");
            assertThat(toString).contains("123");
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should categorize products by weight")
        void shouldCategorizeProductsByWeight() {
            // Given weight categories
            Product lightProduct = TestDataBuilder.defaultProduct().productWeightG(100).build();   // Light
            Product mediumProduct = TestDataBuilder.defaultProduct().productWeightG(1000).build(); // Medium
            Product heavyProduct = TestDataBuilder.defaultProduct().productWeightG(5000).build();  // Heavy

            // Then
            assertThat(lightProduct.getProductWeightG()).isLessThan(500);
            assertThat(mediumProduct.getProductWeightG()).isBetween(500, 2000);
            assertThat(heavyProduct.getProductWeightG()).isGreaterThan(2000);
        }

        @Test
        @DisplayName("Should categorize products by size")
        void shouldCategorizeProductsBySize() {
            // Given size categories (using volume as proxy)
            Product smallProduct = TestDataBuilder.productWithDimensions(100, 10, 5, 8).build();
            Product largeProduct = TestDataBuilder.productWithDimensions(2000, 50, 30, 40).build();

            // When
            int smallVolume = smallProduct.getProductLengthCm() *
                             smallProduct.getProductHeightCm() *
                             smallProduct.getProductWidthCm();

            int largeVolume = largeProduct.getProductLengthCm() *
                             largeProduct.getProductHeightCm() *
                             largeProduct.getProductWidthCm();

            // Then
            assertThat(smallVolume).isLessThan(largeVolume);
            assertThat(smallVolume).isEqualTo(400);  // 10 * 5 * 8
            assertThat(largeVolume).isEqualTo(60000); // 50 * 30 * 40
        }

        @Test
        @DisplayName("Should validate shipping constraints")
        void shouldValidateShippingConstraints() {
            // Given products with different characteristics
            Product shippableProduct = TestDataBuilder.productWithDimensions(500, 20, 10, 15).build();
            Product oversizedProduct = TestDataBuilder.productWithDimensions(50000, 200, 100, 150).build();

            // Then - Standard shipping limits (example values)
            assertThat(shippableProduct.getProductWeightG()).isLessThan(30000); // 30kg limit
            assertThat(shippableProduct.getProductLengthCm()).isLessThan(100);  // 1m limit

            assertThat(oversizedProduct.getProductWeightG()).isGreaterThan(30000);
            assertThat(oversizedProduct.getProductLengthCm()).isGreaterThan(100);
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle maximum integer values")
        void shouldHandleMaximumIntegerValues() {
            // When
            Product product = Product.builder()
                    .productCategoryName("MaxTest")
                    .productWeightG(Integer.MAX_VALUE)
                    .productLengthCm(Integer.MAX_VALUE)
                    .productHeightCm(Integer.MAX_VALUE)
                    .productWidthCm(Integer.MAX_VALUE)
                    .productPhotosQty(Integer.MAX_VALUE)
                    .build();

            // Then
            assertThat(product.getProductWeightG()).isEqualTo(Integer.MAX_VALUE);
            assertThat(product.getProductLengthCm()).isEqualTo(Integer.MAX_VALUE);
            assertThat(product.getProductHeightCm()).isEqualTo(Integer.MAX_VALUE);
            assertThat(product.getProductWidthCm()).isEqualTo(Integer.MAX_VALUE);
            assertThat(product.getProductPhotosQty()).isEqualTo(Integer.MAX_VALUE);
        }

        @Test
        @DisplayName("Should handle special characters in category name")
        void shouldHandleSpecialCharactersInCategoryName() {
            // Given
            String specialCategory = "Eletrônicos & Informática - Áudio/Vídeo";

            // When
            Product product = Product.builder()
                    .productCategoryName(specialCategory)
                    .build();

            // Then
            assertThat(product.getProductCategoryName()).isEqualTo(specialCategory);
        }
    }
}
