package com.marketplace.service;

import com.marketplace.dto.request.OrderPaymentRequestDto;
import com.marketplace.dto.response.OrderPaymentResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface OrderPaymentService {
    Page<OrderPaymentResponseDto> list(Pageable pageable);

    OrderPaymentResponseDto getById(UUID orderId, Integer paymentSequential);

    List<OrderPaymentResponseDto> getByOrderId(UUID orderId);

    List<OrderPaymentResponseDto> getByPaymentType(String paymentType);

    BigDecimal getTotalPaymentValueByOrderId(UUID orderId);

    OrderPaymentResponseDto create(OrderPaymentRequestDto request);

    OrderPaymentResponseDto update(UUID orderId, Integer paymentSequential, OrderPaymentRequestDto request);

    void delete(UUID orderId, Integer paymentSequential);
} 