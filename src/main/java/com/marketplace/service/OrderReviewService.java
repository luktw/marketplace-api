package com.marketplace.service;

import com.marketplace.dto.request.OrderReviewRequestDto;
import com.marketplace.dto.response.OrderReviewResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderReviewService {
    Page<OrderReviewResponseDto> list(Pageable pageable);

    OrderReviewResponseDto getById(UUID reviewId);

    Optional<OrderReviewResponseDto> getByOrderId(UUID orderId);

    List<OrderReviewResponseDto> getByReviewScore(Integer score);

    List<OrderReviewResponseDto> getByReviewScoreGreaterThanEqual(Integer score);

    List<OrderReviewResponseDto> getByReviewCreationDateAfter(LocalDateTime date);

    Double calculateAverageReviewScore();

    OrderReviewResponseDto create(OrderReviewRequestDto request);

    OrderReviewResponseDto update(UUID reviewId, OrderReviewRequestDto request);

    void delete(UUID reviewId);
} 