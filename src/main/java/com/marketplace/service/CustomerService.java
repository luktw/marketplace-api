package com.marketplace.service;

import com.marketplace.dto.request.CustomerRequestDto;
import com.marketplace.dto.response.CustomerResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CustomerService {
    Page<CustomerResponseDto> list(Pageable pageable);

    CustomerResponseDto getById(UUID customerId);

    CustomerResponseDto create(CustomerRequestDto request);

    CustomerResponseDto update(UUID customerId, CustomerRequestDto request);

    void delete(UUID customerId);
}
