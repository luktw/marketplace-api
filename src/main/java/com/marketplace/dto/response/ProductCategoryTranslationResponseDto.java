package com.marketplace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCategoryTranslationResponseDto {
    private String productCategoryName;
    private String productCategoryNameEnglish;
    private Integer productCount; // Additional field for convenience
} 