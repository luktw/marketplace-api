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
public class LeadQualifiedResponseDto {
    private UUID mqlId;
    private LocalDateTime firstContactDate;
    private String landingPageId;
    private String origin;
    private Integer closedDealsCount; // Additional field for convenience
} 