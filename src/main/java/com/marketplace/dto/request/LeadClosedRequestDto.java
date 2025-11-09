package com.marketplace.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadClosedRequestDto {
    
    @NotNull(message = "MQL ID is required")
    private UUID mqlId;
    
    @NotNull(message = "Seller ID is required")
    private UUID sellerId;
    
    @NotBlank(message = "SDR ID is required")
    @Size(max = 50, message = "SDR ID must not exceed 50 characters")
    private String sdrId;
    
    @NotBlank(message = "SR ID is required")
    @Size(max = 50, message = "SR ID must not exceed 50 characters")
    private String srId;
    
    @NotNull(message = "Won date is required")
    private LocalDateTime wonDate;
    
    @NotBlank(message = "Business segment is required")
    @Size(max = 100, message = "Business segment must not exceed 100 characters")
    private String businessSegment;
    
    @NotBlank(message = "Lead type is required")
    @Size(max = 100, message = "Lead type must not exceed 100 characters")
    private String leadType;
    
    @Size(max = 100, message = "Lead behaviour profile must not exceed 100 characters")
    private String leadBehaviourProfile;
    
    private Boolean hasCompany;
    
    private Boolean hasGtin;
    
    @Min(value = 0, message = "Average stock must be non-negative")
    private Integer averageStock;
    
    @Size(max = 100, message = "Business type must not exceed 100 characters")
    private String businessType;
    
    @Min(value = 0, message = "Declared product catalog size must be non-negative")
    private Integer declaredProductCatalogSize;
    
    @DecimalMin(value = "0.0", message = "Declared monthly revenue must be non-negative")
    private BigDecimal declaredMonthlyRevenue;
} 