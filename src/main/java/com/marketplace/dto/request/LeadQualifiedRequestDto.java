package com.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadQualifiedRequestDto {
    
    @NotNull(message = "First contact date is required")
    private LocalDateTime firstContactDate;
    
    @NotBlank(message = "Landing page ID is required")
    @Size(max = 100, message = "Landing page ID must not exceed 100 characters")
    private String landingPageId;
    
    @NotBlank(message = "Origin is required")
    @Size(max = 100, message = "Origin must not exceed 100 characters")
    private String origin;
} 