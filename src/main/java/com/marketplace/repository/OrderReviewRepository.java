package com.marketplace.repository;

import com.marketplace.entity.OrderReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderReviewRepository extends JpaRepository<OrderReview, UUID> {
    
    // Find review by order ID
    Optional<OrderReview> findByOrderId(UUID orderId);
    
    // Find reviews by score
    List<OrderReview> findByReviewScore(Integer score);
    
    // Find reviews with score greater than or equal to a specified value
    List<OrderReview> findByReviewScoreGreaterThanEqual(Integer score);
    
    // Find reviews created after a specified date
    List<OrderReview> findByReviewCreationDateAfter(LocalDateTime date);
    
    // Find reviews containing a specific comment text (case insensitive)
    @Query("SELECT r FROM OrderReview r WHERE LOWER(r.reviewCommentMessage) LIKE LOWER(CONCAT('%', :text, '%'))")
    List<OrderReview> findByReviewCommentMessageContainingIgnoreCase(@Param("text") String text);
    
    // Calculate average review score
    @Query("SELECT AVG(r.reviewScore) FROM OrderReview r")
    Double calculateAverageReviewScore();
    
    // Count reviews by score
    @Query("SELECT r.reviewScore, COUNT(r) FROM OrderReview r GROUP BY r.reviewScore ORDER BY r.reviewScore DESC")
    List<Object[]> countReviewsByScore();
    
    // Delete review by order ID
    @Modifying
    void deleteByOrderId(UUID orderId);
} 