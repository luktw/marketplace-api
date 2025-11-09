package com.marketplace.service.impl;

import com.marketplace.dto.request.ProductCategoryTranslationRequestDto;
import com.marketplace.dto.response.ProductCategoryTranslationResponseDto;
import com.marketplace.entity.ProductCategoryTranslation;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.ProductCategoryTranslationMapper;
import com.marketplace.repository.ProductCategoryTranslationRepository;
import com.marketplace.service.ProductCategoryTranslationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional(readOnly = true)
public class ProductCategoryTranslationServiceImpl implements ProductCategoryTranslationService {

    private final ProductCategoryTranslationRepository productCategoryTranslationRepository;
    private final ProductCategoryTranslationMapper productCategoryTranslationMapper;

    public ProductCategoryTranslationServiceImpl(
            ProductCategoryTranslationRepository productCategoryTranslationRepository,
            ProductCategoryTranslationMapper productCategoryTranslationMapper) {
        this.productCategoryTranslationRepository = productCategoryTranslationRepository;
        this.productCategoryTranslationMapper = productCategoryTranslationMapper;
    }

    @Override
    public Page<ProductCategoryTranslationResponseDto> list(Pageable pageable) {
        return productCategoryTranslationRepository.findAll(pageable)
                .map(this::enrichProductCategoryTranslationResponse);
    }

    @Override
    public ProductCategoryTranslationResponseDto getById(String productCategoryName) {
        ProductCategoryTranslation entity = productCategoryTranslationRepository.findById(productCategoryName)
                .orElseThrow(() -> new NotFoundException("ProductCategoryTranslation not found: " + productCategoryName));
        return enrichProductCategoryTranslationResponse(entity);
    }

    @Override
    public List<ProductCategoryTranslationResponseDto> getCategoriesWithEnglishTranslations() {
        return productCategoryTranslationRepository.findCategoriesWithEnglishTranslations().stream()
                .map(this::enrichProductCategoryTranslationResponse)
                .toList();
    }

    @Override
    public List<String> getAllCategoryNames() {
        return productCategoryTranslationRepository.findAllCategoryNames();
    }

    @Override
    public List<ProductCategoryTranslationResponseDto> getByEnglishName(String englishName) {
        return productCategoryTranslationRepository.findByProductCategoryNameEnglish(englishName).stream()
                .map(this::enrichProductCategoryTranslationResponse)
                .toList();
    }

    @Override
    public boolean existsByProductCategoryName(String categoryName) {
        return productCategoryTranslationRepository.existsByProductCategoryName(categoryName);
    }

    @Override
    @Transactional
    public ProductCategoryTranslationResponseDto create(ProductCategoryTranslationRequestDto request) {
        // Check if category translation already exists
        if (productCategoryTranslationRepository.existsById(request.getProductCategoryName())) {
            throw new IllegalStateException("ProductCategoryTranslation already exists: " + request.getProductCategoryName());
        }
        
        ProductCategoryTranslation entity = productCategoryTranslationMapper.toEntity(request);
        ProductCategoryTranslation saved = productCategoryTranslationRepository.save(entity);
        return enrichProductCategoryTranslationResponse(saved);
    }

    @Override
    @Transactional
    public ProductCategoryTranslationResponseDto update(String productCategoryName, ProductCategoryTranslationRequestDto request) {
        ProductCategoryTranslation entity = productCategoryTranslationRepository.findById(productCategoryName)
                .orElseThrow(() -> new NotFoundException("ProductCategoryTranslation not found: " + productCategoryName));
        
        // Check if trying to change the category name to one that already exists
        if (!entity.getProductCategoryName().equals(request.getProductCategoryName()) && 
                productCategoryTranslationRepository.existsById(request.getProductCategoryName())) {
            throw new IllegalStateException("ProductCategoryTranslation already exists: " + request.getProductCategoryName());
        }
        
        // For primary key updates, we need to delete the old entity and create a new one
        if (!entity.getProductCategoryName().equals(request.getProductCategoryName())) {
            productCategoryTranslationRepository.delete(entity);
            ProductCategoryTranslation newEntity = productCategoryTranslationMapper.toEntity(request);
            ProductCategoryTranslation saved = productCategoryTranslationRepository.save(newEntity);
            return enrichProductCategoryTranslationResponse(saved);
        } else {
            // If primary key isn't changing, we can do a simple update
            productCategoryTranslationMapper.updateEntityFromDto(request, entity);
            ProductCategoryTranslation saved = productCategoryTranslationRepository.save(entity);
            return enrichProductCategoryTranslationResponse(saved);
        }
    }

    @Override
    @Transactional
    public void delete(String productCategoryName) {
        ProductCategoryTranslation entity = productCategoryTranslationRepository.findById(productCategoryName)
                .orElseThrow(() -> new NotFoundException("ProductCategoryTranslation not found: " + productCategoryName));
        productCategoryTranslationRepository.delete(entity);
    }
    
    private ProductCategoryTranslationResponseDto enrichProductCategoryTranslationResponse(ProductCategoryTranslation entity) {
        ProductCategoryTranslationResponseDto dto = productCategoryTranslationMapper.toDto(entity);
        
        // Add product count if available
        if (entity.getProducts() != null) {
            dto.setProductCount(entity.getProducts().size());
        } else {
            dto.setProductCount(0);
        }
        
        return dto;
    }



} 