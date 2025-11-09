package com.marketplace.service.impl;

import com.marketplace.dto.request.OrderItemRequestDto;
import com.marketplace.dto.response.OrderItemResponseDto;
import com.marketplace.entity.OrderItem;
import com.marketplace.entity.OrderItem.OrderItemId;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.OrderItemMapper;
import com.marketplace.repository.OrderItemRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.ProductRepository;
import com.marketplace.repository.SellerRepository;
import com.marketplace.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;
    private final OrderItemMapper orderItemMapper;

    @Override
    public Page<OrderItemResponseDto> list(Pageable pageable) {
        return orderItemRepository.findAll(pageable)
                .map(this::enrichOrderItemResponse);
    }

    @Override
    public OrderItemResponseDto getById(UUID orderId, Integer orderItemId) {
        OrderItem entity = orderItemRepository.findById(new OrderItemId(orderId, orderItemId))
                .orElseThrow(() -> new NotFoundException("OrderItem not found: " + orderId + "/" + orderItemId));
        return enrichOrderItemResponse(entity);
    }

    @Override
    public List<OrderItemResponseDto> getByOrderId(UUID orderId) {
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new NotFoundException("Order not found: " + orderId);
        }
        
        return orderItemRepository.findByOrderId(orderId).stream()
                .map(this::enrichOrderItemResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderItemResponseDto create(OrderItemRequestDto request) {
        // Verify references exist
        verifyReferences(request);
        
        OrderItem entity = orderItemMapper.toEntity(request);
        OrderItem saved = orderItemRepository.save(entity);
        return enrichOrderItemResponse(saved);
    }

    @Override
    @Transactional
    public OrderItemResponseDto update(UUID orderId, Integer orderItemId, OrderItemRequestDto request) {
        // Verify references exist
        verifyReferences(request);
        
        OrderItem entity = orderItemRepository.findById(new OrderItemId(orderId, orderItemId))
                .orElseThrow(() -> new NotFoundException("OrderItem not found: " + orderId + "/" + orderItemId));
        
        orderItemMapper.updateEntityFromDto(request, entity);
        OrderItem saved = orderItemRepository.save(entity);
        return enrichOrderItemResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID orderId, Integer orderItemId) {
        if (!orderItemRepository.existsById(new OrderItemId(orderId, orderItemId))) {
            throw new NotFoundException("OrderItem not found: " + orderId + "/" + orderItemId);
        }
        orderItemRepository.deleteById(new OrderItemId(orderId, orderItemId));
    }
    
    private void verifyReferences(OrderItemRequestDto request) {
        // Verify order exists
        if (!orderRepository.existsById(request.getOrderId())) {
            throw new NotFoundException("Order not found: " + request.getOrderId());
        }
        
        // Verify product exists
        if (!productRepository.existsById(request.getProductId())) {
            throw new NotFoundException("Product not found: " + request.getProductId());
        }
        
        // Verify seller exists
        if (!sellerRepository.existsById(request.getSellerId())) {
            throw new NotFoundException("Seller not found: " + request.getSellerId());
        }
    }
    
    private OrderItemResponseDto enrichOrderItemResponse(OrderItem entity) {
        OrderItemResponseDto baseDto = orderItemMapper.toDto(entity);
        
        return new OrderItemResponseDto(
                baseDto.orderId(),
                baseDto.orderItemId(),
                baseDto.productId(),
                baseDto.sellerId(),
                baseDto.shippingLimitDate(),
                baseDto.price(),
                baseDto.freightValue(),
                generateProductDisplayName(entity),
                generateSellerDisplayName(entity)
        );
    }
    
    private String generateProductDisplayName(OrderItem entity) {
        return (entity.getProduct() != null) ? 
                "Product " + entity.getProductId().toString().substring(0, 8) : null;
    }
    
    private String generateSellerDisplayName(OrderItem entity) {
        return (entity.getSeller() != null) ? 
                "Seller " + entity.getSellerId().toString().substring(0, 8) : null;
    }
} 