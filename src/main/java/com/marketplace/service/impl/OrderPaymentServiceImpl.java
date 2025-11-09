package com.marketplace.service.impl;

import com.marketplace.dto.request.OrderPaymentRequestDto;
import com.marketplace.dto.response.OrderPaymentResponseDto;
import com.marketplace.entity.OrderPayment;
import com.marketplace.entity.OrderPayment.OrderPaymentId;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.OrderPaymentMapper;
import com.marketplace.repository.OrderPaymentRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.service.OrderPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderPaymentServiceImpl implements OrderPaymentService {

    private final OrderPaymentRepository orderPaymentRepository;
    private final OrderRepository orderRepository;
    private final OrderPaymentMapper orderPaymentMapper;

    @Override
    public Page<OrderPaymentResponseDto> list(Pageable pageable) {
        return orderPaymentRepository.findAll(pageable)
                .map(this::enrichOrderPaymentResponse);
    }

    @Override
    public OrderPaymentResponseDto getById(UUID orderId, Integer paymentSequential) {
        OrderPayment entity = orderPaymentRepository.findById(new OrderPaymentId(orderId, paymentSequential))
                .orElseThrow(() -> new NotFoundException("OrderPayment not found: " + orderId + "/" + paymentSequential));
        return enrichOrderPaymentResponse(entity);
    }

    @Override
    public List<OrderPaymentResponseDto> getByOrderId(UUID orderId) {
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new NotFoundException("Order not found: " + orderId);
        }
        
        return orderPaymentRepository.findByOrderId(orderId).stream()
                .map(this::enrichOrderPaymentResponse)
                .toList();
    }

    @Override
    public List<OrderPaymentResponseDto> getByPaymentType(String paymentType) {
        return orderPaymentRepository.findByPaymentType(paymentType).stream()
                .map(this::enrichOrderPaymentResponse)
                .toList();
    }

    @Override
    public BigDecimal getTotalPaymentValueByOrderId(UUID orderId) {
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new NotFoundException("Order not found: " + orderId);
        }
        
        BigDecimal total = orderPaymentRepository.findTotalPaymentValueByOrderId(orderId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional
    public OrderPaymentResponseDto create(OrderPaymentRequestDto request) {
        // Verify order exists
        if (!orderRepository.existsById(request.getOrderId())) {
            throw new NotFoundException("Order not found: " + request.getOrderId());
        }
        
        OrderPayment entity = orderPaymentMapper.toEntity(request);
        OrderPayment saved = orderPaymentRepository.save(entity);
        return enrichOrderPaymentResponse(saved);
    }

    @Override
    @Transactional
    public OrderPaymentResponseDto update(UUID orderId, Integer paymentSequential, OrderPaymentRequestDto request) {
        // Verify order exists
        if (!orderRepository.existsById(request.getOrderId())) {
            throw new NotFoundException("Order not found: " + request.getOrderId());
        }
        
        OrderPayment entity = orderPaymentRepository.findById(new OrderPaymentId(orderId, paymentSequential))
                .orElseThrow(() -> new NotFoundException("OrderPayment not found: " + orderId + "/" + paymentSequential));
        
        orderPaymentMapper.updateEntityFromDto(request, entity);
        OrderPayment saved = orderPaymentRepository.save(entity);
        return enrichOrderPaymentResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID orderId, Integer paymentSequential) {
        if (!orderPaymentRepository.existsById(new OrderPaymentId(orderId, paymentSequential))) {
            throw new NotFoundException("OrderPayment not found: " + orderId + "/" + paymentSequential);
        }
        orderPaymentRepository.deleteById(new OrderPaymentId(orderId, paymentSequential));
    }
    
    private OrderPaymentResponseDto enrichOrderPaymentResponse(OrderPayment entity) {
        OrderPaymentResponseDto baseDto = orderPaymentMapper.toDto(entity);
        
        // Enrich with order status if available
        String orderStatus = (entity.getOrder() != null) ? entity.getOrder().getOrderStatus() : null;
        
        return new OrderPaymentResponseDto(
                baseDto.orderId(),
                baseDto.paymentSequential(),
                baseDto.paymentType(),
                baseDto.paymentInstallments(),
                baseDto.paymentValue(),
                orderStatus
        );
    }
} 