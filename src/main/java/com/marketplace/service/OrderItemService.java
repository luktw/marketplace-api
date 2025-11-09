package com.marketplace.service;

import com.marketplace.dto.request.OrderItemRequestDto;
import com.marketplace.dto.response.OrderItemResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface OrderItemService {
    Page<OrderItemResponseDto> list(Pageable pageable);

    OrderItemResponseDto getById(UUID orderId, Integer orderItemId);

    List<OrderItemResponseDto> getByOrderId(UUID orderId);

    OrderItemResponseDto create(OrderItemRequestDto request);

    OrderItemResponseDto update(UUID orderId, Integer orderItemId, OrderItemRequestDto request);

    void delete(UUID orderId, Integer orderItemId);
} 