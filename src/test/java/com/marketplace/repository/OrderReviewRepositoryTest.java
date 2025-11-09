package com.marketplace.repository;

import com.marketplace.entity.Order;
import com.marketplace.entity.OrderReview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

/**
 * Unit tests for OrderReviewRepository
 * Tests custom queries for review filtering and aggregation
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Order Review Repository Tests")
class OrderReviewRepositoryTest {

    private final TestEntityManager entityManager;
    private final OrderReviewRepository orderReviewRepository;

    private UUID orderId1;
    private UUID orderId2;
    private LocalDateTime baseDate;

    OrderReviewRepositoryTest(
            @Autowired TestEntityManager entityManager,
            @Autowired OrderReviewRepository orderReviewRepository) {
        this.entityManager = entityManager;
        this.orderReviewRepository = orderReviewRepository;
    }

    @BeforeEach
    void setUp() {
        baseDate = LocalDateTime.now();

        // Create orders first
        Order order1 = Order.builder()
                .orderStatus("delivered")
                .orderPurchaseTimestamp(baseDate.minusDays(10))
                .orderDeliveredCustomerDate(baseDate.minusDays(3))
                .build();

        Order order2 = Order.builder()
                .orderStatus("delivered")
                .orderPurchaseTimestamp(baseDate.minusDays(15))
                .orderDeliveredCustomerDate(baseDate.minusDays(8))
                .build();

        order1 = entityManager.persist(order1);
        order2 = entityManager.persist(order2);

        orderId1 = order1.getOrderId();
        orderId2 = order2.getOrderId();

        // Create sample order reviews - set order relationship, orderId will be managed by database
        OrderReview review1 = OrderReview.builder()
                .order(order1)
                .reviewScore(5)
                .reviewCommentTitle("Excellent product")
                .reviewCommentMessage("Very satisfied with my purchase. Fast delivery and great quality.")
                .reviewCreationDate(baseDate.minusDays(2))
                .reviewAnswerTimestamp(baseDate.minusDays(1))
                .build();

        OrderReview review2 = OrderReview.builder()
                .order(order2)
                .reviewScore(3)
                .reviewCommentTitle("Average product")
                .reviewCommentMessage("Product is okay but delivery was slow.")
                .reviewCreationDate(baseDate.minusDays(7))
                .reviewAnswerTimestamp(baseDate.minusDays(6))
                .build();

        review1 = entityManager.persist(review1);
        review2 = entityManager.persist(review2);
        entityManager.flush();
        entityManager.refresh(review1);  // Refresh to get the populated orderId
        entityManager.refresh(review2);  // Refresh to get the populated orderId
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethodsTests {

        @Test
        @DisplayName("Should find review by order ID")
        void shouldFindReviewByOrderId() {
            // When
            Optional<OrderReview> result = orderReviewRepository.findByOrderId(orderId1);

            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getReviewScore()).isEqualTo(5);
            assertThat(result.get().getReviewCommentTitle()).isEqualTo("Excellent product");
        }

        @Test
        @DisplayName("Should find reviews by score")
        void shouldFindReviewsByScore() {
            // When
            List<OrderReview> result = orderReviewRepository.findByReviewScore(5);

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getOrderId()).isEqualTo(orderId1);
        }

        @Test
        @DisplayName("Should find reviews with score greater than or equal to threshold")
        void shouldFindReviewsByScoreGreaterThanEqual() {
            // When
            List<OrderReview> result = orderReviewRepository.findByReviewScoreGreaterThanEqual(4);

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getReviewScore()).isEqualTo(5);
        }

        @Test
        @DisplayName("Should find reviews created after date")
        void shouldFindReviewsByCreationDateAfter() {
            // When
            List<OrderReview> result = orderReviewRepository.findByReviewCreationDateAfter(baseDate.minusDays(5));

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getOrderId()).isEqualTo(orderId1);
        }

        @Test
        @DisplayName("Should find reviews by comment message containing keyword")
        void shouldFindReviewsByCommentMessageContaining() {
            // When
            List<OrderReview> result = orderReviewRepository.findByReviewCommentMessageContainingIgnoreCase("delivery");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Should calculate average review score")
        void shouldCalculateAverageReviewScore() {
            // When
            Double result = orderReviewRepository.calculateAverageReviewScore();

            // Then
            assertThat(result).isEqualTo(4.0); // (5 + 3) / 2 = 4.0
        }

        @Test
        @DisplayName("Should count reviews by score")
        void shouldCountReviewsByScore() {
            // When
            List<Object[]> result = orderReviewRepository.countReviewsByScore();

            // Then
            assertThat(result).hasSize(2);

            // Check that we have the right counts for each score
            for (Object[] row : result) {
                Integer score = (Integer) row[0];
                Long count = (Long) row[1];

                if (score == 5) {
                    assertThat(count).isEqualTo(1L);
                } else if (score == 3) {
                    assertThat(count).isEqualTo(1L);
                }
            }
        }

        @Test
        @DisplayName("Should delete review by order ID")
        void shouldDeleteReviewByOrderId() {
            // When
            orderReviewRepository.deleteByOrderId(orderId1);
            entityManager.flush();

            // Then
            Optional<OrderReview> remaining = orderReviewRepository.findByOrderId(orderId1);
            assertThat(remaining).isEmpty();

            // Verify other reviews still exist
            List<OrderReview> allReviews = orderReviewRepository.findAll();
            assertThat(allReviews).hasSize(1);
            assertThat(allReviews.get(0).getOrderId()).isEqualTo(orderId2);
        }
    }
}
