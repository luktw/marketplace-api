package com.marketplace.service;

import com.marketplace.dto.request.SellerRequestDto;
import com.marketplace.dto.response.SellerResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface SellerService {
    Page<SellerResponseDto> list(Pageable pageable);

    SellerResponseDto getById(UUID sellerId);

    List<SellerResponseDto> getByState(String state);

    List<SellerResponseDto> getByCity(String city);

    List<SellerResponseDto> getByZipCodePrefix(String zipCodePrefix);

    List<SellerResponseDto> getByStateAndCity(String state, String city);

    List<SellerResponseDto> getSellersWithOrders();

    Long countByState(String state);

    SellerResponseDto create(SellerRequestDto request);

    SellerResponseDto update(UUID sellerId, SellerRequestDto request);

    void delete(UUID sellerId);
} 