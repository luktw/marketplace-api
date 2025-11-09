package com.marketplace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderReviewResponseDto {
    private UUID reviewId;
    private UUID orderId;
    private Integer reviewScore;
    private String reviewCommentTitle;
    private String reviewCommentMessage;
    private LocalDateTime reviewCreationDate;
    private LocalDateTime reviewAnswerTimestamp;
    private String orderStatus; // Additional field for convenience
} 