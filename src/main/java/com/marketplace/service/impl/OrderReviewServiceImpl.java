package com.marketplace.service.impl;

import com.marketplace.dto.request.OrderReviewRequestDto;
import com.marketplace.dto.response.OrderReviewResponseDto;
import com.marketplace.entity.OrderReview;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.OrderReviewMapper;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.OrderReviewRepository;
import com.marketplace.service.OrderReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderReviewServiceImpl implements OrderReviewService {

    private final OrderReviewRepository orderReviewRepository;
    private final OrderRepository orderRepository;
    private final OrderReviewMapper orderReviewMapper;

    @Override
    public Page<OrderReviewResponseDto> list(Pageable pageable) {
        return orderReviewRepository.findAll(pageable)
                .map(this::enrichOrderReviewResponse);
    }

    @Override
    public OrderReviewResponseDto getById(UUID reviewId) {
        OrderReview entity = orderReviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("OrderReview not found: " + reviewId));
        return enrichOrderReviewResponse(entity);
    }

    @Override
    public Optional<OrderReviewResponseDto> getByOrderId(UUID orderId) {
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new NotFoundException("Order not found: " + orderId);
        }
        
        return orderReviewRepository.findByOrderId(orderId)
                .map(this::enrichOrderReviewResponse);
    }

    @Override
    public List<OrderReviewResponseDto> getByReviewScore(Integer reviewScore) {
        return orderReviewRepository.findByReviewScore(reviewScore).stream()
                .map(this::enrichOrderReviewResponse)
                .toList();
    }

    @Override
    public List<OrderReviewResponseDto> getByReviewScoreGreaterThanEqual(Integer reviewScore) {
        return orderReviewRepository.findByReviewScoreGreaterThanEqual(reviewScore).stream()
                .map(this::enrichOrderReviewResponse)
                .toList();
    }

    @Override
    public List<OrderReviewResponseDto> getByReviewCreationDateAfter(LocalDateTime date) {
        return orderReviewRepository.findByReviewCreationDateAfter(date).stream()
                .map(this::enrichOrderReviewResponse)
                .toList();
    }



    @Override
    public Double calculateAverageReviewScore() {
        return orderReviewRepository.calculateAverageReviewScore();
    }

    @Override
    @Transactional
    public OrderReviewResponseDto create(OrderReviewRequestDto request) {
        // Verify order exists
        if (!orderRepository.existsById(request.getOrderId())) {
            throw new NotFoundException("Order not found: " + request.getOrderId());
        }
        
        // Check if review already exists for this order
        if (orderReviewRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new IllegalStateException("Review already exists for order: " + request.getOrderId());
        }
        
        OrderReview entity = orderReviewMapper.toEntity(request);
        OrderReview saved = orderReviewRepository.save(entity);
        return enrichOrderReviewResponse(saved);
    }

    @Override
    @Transactional
    public OrderReviewResponseDto update(UUID reviewId, OrderReviewRequestDto request) {
        // Verify order exists
        if (!orderRepository.existsById(request.getOrderId())) {
            throw new NotFoundException("Order not found: " + request.getOrderId());
        }
        
        OrderReview entity = orderReviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("OrderReview not found: " + reviewId));
        
        // Check if trying to change the order ID to a different order that already has a review
        if (!entity.getOrderId().equals(request.getOrderId()) && 
                orderReviewRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new IllegalStateException("Review already exists for order: " + request.getOrderId());
        }
        
        orderReviewMapper.updateEntityFromDto(request, entity);
        OrderReview saved = orderReviewRepository.save(entity);
        return enrichOrderReviewResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID reviewId) {
        if (!orderReviewRepository.existsById(reviewId)) {
            throw new NotFoundException("OrderReview not found: " + reviewId);
        }
        orderReviewRepository.deleteById(reviewId);
    }
    
    private OrderReviewResponseDto enrichOrderReviewResponse(OrderReview entity) {
        OrderReviewResponseDto dto = orderReviewMapper.toDto(entity);
        
        // Enrich with order status if available
        if (entity.getOrder() != null) {
            dto.setOrderStatus(entity.getOrder().getOrderStatus());
        }
        
        return dto;
    }
} 