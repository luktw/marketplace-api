package com.marketplace.service;

import com.marketplace.dto.request.ProductRequestDto;
import com.marketplace.dto.response.ProductResponseDto;

import java.util.UUID;

/**
 * Service interface for Product entity operations.
 * Extends CrudService to inherit standard CRUD operations.
 */
public interface ProductService extends CrudService<UUID, ProductRequestDto, ProductResponseDto> {
    // Additional product-specific methods can be added here
}
