package com.marketplace.service.impl;

import com.marketplace.dto.request.ProductRequestDto;
import com.marketplace.dto.response.ProductResponseDto;
import com.marketplace.entity.Product;
import com.marketplace.mapper.CrudMapper;
import com.marketplace.mapper.ProductMapper;
import com.marketplace.repository.ProductRepository;
import com.marketplace.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service implementation for Product entity operations.
 * Extends AbstractCrudService to inherit standard CRUD operations with Template Method pattern.
 * All common CRUD logic is handled by the base class, eliminating code duplication.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl
        extends AbstractCrudService<Product, UUID, ProductRequestDto, ProductResponseDto>
        implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    protected JpaRepository<Product, UUID> getRepository() {
        return productRepository;
    }

    @Override
    protected CrudMapper<Product, ProductRequestDto, ProductResponseDto> getMapper() {
        return productMapper;
    }

    @Override
    protected String getEntityName() {
        return "Product";
    }

    // Additional product-specific methods can be added here
}
