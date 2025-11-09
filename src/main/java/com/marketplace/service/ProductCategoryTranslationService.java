package com.marketplace.service;

import com.marketplace.dto.request.ProductCategoryTranslationRequestDto;
import com.marketplace.dto.response.ProductCategoryTranslationResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductCategoryTranslationService {
    Page<ProductCategoryTranslationResponseDto> list(Pageable pageable);

    ProductCategoryTranslationResponseDto getById(String productCategoryName);

    List<ProductCategoryTranslationResponseDto> getCategoriesWithEnglishTranslations();

    List<String> getAllCategoryNames();

    List<ProductCategoryTranslationResponseDto> getByEnglishName(String englishName);

    boolean existsByProductCategoryName(String categoryName);

    ProductCategoryTranslationResponseDto create(ProductCategoryTranslationRequestDto request);

    ProductCategoryTranslationResponseDto update(String productCategoryName, ProductCategoryTranslationRequestDto request);

    void delete(String productCategoryName);
} 