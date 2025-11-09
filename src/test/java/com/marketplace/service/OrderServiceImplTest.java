package com.marketplace.service;

import com.marketplace.dto.request.OrderRequestDto;
import com.marketplace.dto.response.OrderResponseDto;
import com.marketplace.entity.Customer;
import com.marketplace.entity.Order;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.OrderMapper;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.service.impl.OrderServiceImpl;
import com.marketplace.service.validator.OrderValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderValidator orderValidator;

    @InjectMocks
    private OrderServiceImpl orderService;

    private UUID orderId;
    private Order entity;
    private OrderResponseDto dto;
    private Customer customer;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        customer = Customer.builder()
                .customerId(UUID.randomUUID())
                .customerUniqueId("CUST123")
                .build();
        entity = Order.builder()
                .orderId(orderId)
                .customer(customer)
                .orderStatus("CREATED")
                .orderPurchaseTimestamp(LocalDateTime.now())
                .build();
        dto = new OrderResponseDto(
                orderId,
                customer.getCustomerId(),
                "CREATED",
                null,
                null,
                null,
                null,
                null
        );
    }

    @Test
    void shouldReturnPageOfOrdersWhenListing() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(orderRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(orderMapper.toDto(entity)).thenReturn(dto);

        Page<OrderResponseDto> page = orderService.list(pageable);

        assertThat(page.getContent()).containsExactly(dto);
        verify(orderRepository).findAll(pageable);
    }

    @Test
    void shouldReturnOrderWhenFoundById() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(entity));
        when(orderMapper.toDto(entity)).thenReturn(dto);

        assertThat(orderService.getById(orderId)).isEqualTo(dto);
        verify(orderRepository).findById(orderId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderNotFoundById() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getById(orderId))
                .isInstanceOf(NotFoundException.class);
        verify(orderRepository).findById(orderId);
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        OrderRequestDto req = new OrderRequestDto(
            customer.getCustomerId(),
            "PENDING",
            LocalDateTime.now().plusDays(7)
        );
        Order entity = Order.builder()
                .customer(customer)
                .orderStatus("PENDING")
                .orderEstimatedDeliveryDate(req.orderEstimatedDeliveryDate())
                .build();
        Order saved = Order.builder()
                .orderId(orderId)
                .customer(customer)
                .orderStatus("PENDING")
                .orderEstimatedDeliveryDate(req.orderEstimatedDeliveryDate())
                .build();
        OrderResponseDto expectedDto = new OrderResponseDto(
                orderId,
                customer.getCustomerId(),
                "PENDING",
                null,
                null,
                null,
                null,
                req.orderEstimatedDeliveryDate()
        );

        when(customerRepository.findById(customer.getCustomerId())).thenReturn(Optional.of(customer));
        when(orderMapper.toEntity(req)).thenReturn(entity);
        when(orderRepository.save(entity)).thenReturn(saved);
        when(orderMapper.toDto(saved)).thenReturn(expectedDto);

        OrderResponseDto result = orderService.create(req);

        assertThat(result).isEqualTo(expectedDto);
        verify(customerRepository).findById(customer.getCustomerId());
        verify(orderMapper).toEntity(req);
        verify(orderRepository).save(entity);
        verify(orderMapper).toDto(saved);
    }

    @Test
    void shouldUpdateOrderSuccessfully() {
        OrderRequestDto req = new OrderRequestDto(null, "PROCESSING", null);
        Order existing = Order.builder()
                .orderId(orderId)
                .customer(customer)
                .orderStatus("PENDING")
                .build();
        Order saved = Order.builder()
                .orderId(orderId)
                .customer(customer)
                .orderStatus("PROCESSING")
                .build();
        OrderResponseDto expectedDto = new OrderResponseDto(
                orderId,
                customer.getCustomerId(),
                "PROCESSING",
                null,
                null,
                null,
                null,
                null
        );

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(existing));
        doAnswer(invocation -> {
            OrderRequestDto source = invocation.getArgument(0);
            Order target = invocation.getArgument(1);
            if (source.orderStatus() != null) target.setOrderStatus(source.orderStatus());
            if (source.orderEstimatedDeliveryDate() != null) target.setOrderEstimatedDeliveryDate(source.orderEstimatedDeliveryDate());
            return null;
        }).when(orderMapper).updateEntityFromDto(eq(req), eq(existing));
        when(orderRepository.save(existing)).thenReturn(saved);
        when(orderMapper.toDto(saved)).thenReturn(expectedDto);

        OrderResponseDto result = orderService.update(orderId, req);

        assertThat(result).isEqualTo(expectedDto);
        verify(orderRepository).findById(orderId);
        verify(orderMapper).updateEntityFromDto(req, existing);
        verify(orderRepository).save(existing);
        verify(orderMapper).toDto(saved);
    }

    @Test
    void shouldDeleteOrderSuccessfully() {
        when(orderRepository.existsById(orderId)).thenReturn(true);

        orderService.delete(orderId);

        verify(orderRepository).existsById(orderId);
        verify(orderRepository).deleteById(orderId);
    }
}
