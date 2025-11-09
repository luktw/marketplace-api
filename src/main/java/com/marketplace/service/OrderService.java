package com.marketplace.service;

import com.marketplace.dto.request.OrderRequestDto;
import com.marketplace.dto.response.OrderResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {
    Page<OrderResponseDto> list(Pageable pageable);

    OrderResponseDto getById(UUID orderId);

    OrderResponseDto create(OrderRequestDto request);

    OrderResponseDto update(UUID orderId, OrderRequestDto request);

    void delete(UUID orderId);
}
