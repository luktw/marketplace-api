package com.marketplace.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class OrderReviewRequestDto {
    
    @NotNull(message = "Order ID is required")
    private UUID orderId;
    
    @NotNull(message = "Review score is required")
    @Min(value = 1, message = "Review score must be between 1 and 5")
    @Max(value = 5, message = "Review score must be between 1 and 5")
    private Integer reviewScore;
    
    @Size(max = 255, message = "Review comment title must not exceed 255 characters")
    private String reviewCommentTitle;
    
    @Size(max = 1000, message = "Review comment message must not exceed 1000 characters")
    private String reviewCommentMessage;
    
    @NotNull(message = "Review creation date is required")
    private LocalDateTime reviewCreationDate;
    
    private LocalDateTime reviewAnswerTimestamp;
} 