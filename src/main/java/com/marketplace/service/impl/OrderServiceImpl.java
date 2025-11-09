package com.marketplace.service.impl;

import com.marketplace.dto.request.OrderRequestDto;
import com.marketplace.dto.response.OrderResponseDto;
import com.marketplace.entity.Customer;
import com.marketplace.entity.Order;
import com.marketplace.entity.OrderStatus;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.OrderMapper;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.service.OrderService;
import com.marketplace.service.validator.OrderValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final OrderMapper orderMapper;
    private final OrderValidator orderValidator;

    @Override
    public Page<OrderResponseDto> list(Pageable pageable) {
        return orderRepository.findAll(pageable).map(orderMapper::toDto);
    }

    @Override
    public OrderResponseDto getById(UUID orderId) {
        Order entity = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found with ID: " + orderId.toString().substring(0, 8)));
        return orderMapper.toDto(entity);
    }

    @Override
    @Transactional
    public OrderResponseDto create(OrderRequestDto request) {
        // Validate order status if provided
        if (request.orderStatus() != null && !OrderStatus.isValidStatus(request.orderStatus())) {
            throw new IllegalArgumentException("Invalid order status: " + request.orderStatus());
        }
        
        // Validate and fetch customer if provided
        Customer customer = null;
        if (request.customerId() != null) {
            customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + request.customerId().toString().substring(0, 8)));
        }
        
        Order entity = orderMapper.toEntity(request);
        if (customer != null) {
            entity.setCustomer(customer);
        }
        
        // Validate timestamp chronology
        orderValidator.validateTimestampChronology(entity);
        
        Order saved = orderRepository.save(entity);
        return orderMapper.toDto(saved);
    }

    @Override
    @Transactional
    public OrderResponseDto update(UUID orderId, OrderRequestDto request) {
        Order entity = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found with ID: " + orderId.toString().substring(0, 8)));
        
        // Validate order status transition if provided
        if (request.orderStatus() != null) {
            if (!OrderStatus.isValidStatus(request.orderStatus())) {
                throw new IllegalArgumentException("Invalid order status: " + request.orderStatus());
            }
            
            String currentStatus = entity.getOrderStatus();
            if (!OrderStatus.isValidTransition(currentStatus, request.orderStatus())) {
                throw new IllegalArgumentException(
                    String.format("Invalid status transition from %s to %s", currentStatus, request.orderStatus()));
            }
        }
        
        // Validate and update customer if provided
        if (request.customerId() != null) {
            Customer customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + request.customerId().toString().substring(0, 8)));
            entity.setCustomer(customer);
        }
        
        orderMapper.updateEntityFromDto(request, entity);

        // Validate timestamp chronology after updates
        orderValidator.validateTimestampChronology(entity);
        
        Order saved = orderRepository.save(entity);
        return orderMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(UUID orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new NotFoundException("Order not found with ID: " + orderId.toString().substring(0, 8));
        }
        orderRepository.deleteById(orderId);
    }

    /**
     * Async method to process bulk order operations using virtual threads.
     * This demonstrates Java 21 virtual threads for I/O-bound operations.
     * 
     * @param orderRequests List of order requests to process
     * @return CompletableFuture containing successfully processed orders
     */
    @Async("taskExecutor")
    public CompletableFuture<BulkOrderResult> processBulkOrdersAsync(List<OrderRequestDto> orderRequests) {
        log.info("Processing {} orders asynchronously on thread: {}", 
                orderRequests.size(), Thread.currentThread().getName());
        
        List<OrderResponseDto> successfulOrders = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (int i = 0; i < orderRequests.size(); i++) {
            OrderRequestDto request = orderRequests.get(i);
            try {
                // Simulate some processing time
                Thread.sleep(100); // Virtual threads handle this efficiently
                
                // Validate order status if provided
                if (request.orderStatus() != null && !OrderStatus.isValidStatus(request.orderStatus())) {
                    throw new IllegalArgumentException("Invalid order status: " + request.orderStatus());
                }
                
                // Validate and fetch customer if provided
                Customer customer = null;
                if (request.customerId() != null) {
                    customer = customerRepository.findById(request.customerId())
                            .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + request.customerId().toString().substring(0, 8)));
                }
                
                Order entity = orderMapper.toEntity(request);
                if (customer != null) {
                    entity.setCustomer(customer);
                }

                // Validate timestamp chronology
                orderValidator.validateTimestampChronology(entity);
                
                Order saved = orderRepository.save(entity);
                successfulOrders.add(orderMapper.toDto(saved));
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                String error = String.format("Processing interrupted at order %d", i + 1);
                log.error(error, e);
                errors.add(error);
                break; // Stop processing on interruption
            } catch (Exception e) {
                String error = String.format("Failed to process order %d: %s", i + 1, e.getMessage());
                log.error(error, e);
                errors.add(error);
                // Continue processing other orders
            }
        }
        
        log.info("Completed processing {} orders - {} successful, {} errors", 
                orderRequests.size(), successfulOrders.size(), errors.size());
        
        return CompletableFuture.completedFuture(new BulkOrderResult(successfulOrders, errors));
    }
    
    /**
     * Result object for bulk order processing operations.
     */
    public static record BulkOrderResult(
            List<OrderResponseDto> successfulOrders,
            List<String> errors
    ) {}
}
