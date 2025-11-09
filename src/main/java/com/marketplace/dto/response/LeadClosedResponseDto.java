package com.marketplace.dto.response;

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
public class LeadClosedResponseDto {
    private UUID mqlId;
    private UUID sellerId;
    private String sdrId;
    private String srId;
    private LocalDateTime wonDate;
    private String businessSegment;
    private String leadType;
    private String leadBehaviourProfile;
    private Boolean hasCompany;
    private Boolean hasGtin;
    private Integer averageStock;
    private String businessType;
    private Integer declaredProductCatalogSize;
    private BigDecimal declaredMonthlyRevenue;
    private String sellerCity; // Additional field for convenience
    private String sellerState; // Additional field for convenience
} 