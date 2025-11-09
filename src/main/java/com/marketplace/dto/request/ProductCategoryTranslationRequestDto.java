package com.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCategoryTranslationRequestDto {
    
    @NotBlank(message = "Product category name is required")
    @Size(max = 255, message = "Product category name must not exceed 255 characters")
    private String productCategoryName;
    
    @Size(max = 255, message = "Product category name English must not exceed 255 characters")
    private String productCategoryNameEnglish;
} 