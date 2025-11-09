package com.marketplace.service;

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
import com.marketplace.service.impl.OrderItemServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderItemServiceImplTest {

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private OrderItemMapper orderItemMapper;

    @InjectMocks
    private OrderItemServiceImpl orderItemService;

    private UUID orderId;
    private Integer orderItemId;
    private UUID productId;
    private UUID sellerId;
    private OrderItem orderItem;
    private OrderItemRequestDto requestDto;
    private OrderItemResponseDto responseDto;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        orderItemId = 1;
        productId = UUID.randomUUID();
        sellerId = UUID.randomUUID();

        orderItem = OrderItem.builder()
                .orderId(orderId)
                .orderItemId(orderItemId)
                .productId(productId)
                .sellerId(sellerId)
                .shippingLimitDate(LocalDateTime.now().plusDays(7))
                .price(new BigDecimal("100.00"))
                .freightValue(new BigDecimal("10.00"))
                .build();

        requestDto = OrderItemRequestDto.builder()
                .orderId(orderId)
                .orderItemId(orderItemId)
                .productId(productId)
                .sellerId(sellerId)
                .shippingLimitDate(LocalDateTime.now().plusDays(7))
                .price(new BigDecimal("100.00"))
                .freightValue(new BigDecimal("10.00"))
                .build();

        responseDto = new OrderItemResponseDto(
                orderId,
                orderItemId,
                productId,
                sellerId,
                LocalDateTime.now().plusDays(7),
                new BigDecimal("100.00"),
                new BigDecimal("10.00"),
                "Test Product",
                "Test Seller"
        );
    }

    @Test
    void shouldReturnPageOfOrderItemsWhenListing() {
        Pageable pageable = Pageable.unpaged();
        Page<OrderItem> page = new PageImpl<>(List.of(orderItem));
        when(orderItemRepository.findAll(pageable)).thenReturn(page);
        when(orderItemMapper.toDto(any(OrderItem.class))).thenReturn(responseDto);

        Page<OrderItemResponseDto> result = orderItemService.list(pageable);

        assertThat(result).isNotEmpty();
        assertThat(result.getContent().get(0).orderId()).isEqualTo(orderId);
        verify(orderItemRepository).findAll(pageable);
    }

    @Test
    void shouldReturnOrderItemWhenFoundById() {
        OrderItemId orderItemId = new OrderItemId(this.orderId, this.orderItemId);
        when(orderItemRepository.findById(orderItemId)).thenReturn(Optional.of(orderItem));
        when(orderItemMapper.toDto(orderItem)).thenReturn(responseDto);

        OrderItemResponseDto result = orderItemService.getById(this.orderId, this.orderItemId);

        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(this.orderId);
        assertThat(result.orderItemId()).isEqualTo(this.orderItemId);
        verify(orderItemRepository).findById(orderItemId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderItemNotFoundById() {
        OrderItemId orderItemId = new OrderItemId(this.orderId, this.orderItemId);
        when(orderItemRepository.findById(orderItemId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
            orderItemService.getById(this.orderId, this.orderItemId)
        );
        verify(orderItemRepository).findById(orderItemId);
    }

    @Test
    void shouldReturnOrderItemsWhenFoundByOrderId() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderItemRepository.findByOrderId(orderId)).thenReturn(List.of(orderItem));
        when(orderItemMapper.toDto(orderItem)).thenReturn(responseDto);

        List<OrderItemResponseDto> result = orderItemService.getByOrderId(orderId);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).orderId()).isEqualTo(orderId);
        verify(orderRepository).existsById(orderId);
        verify(orderItemRepository).findByOrderId(orderId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderNotFoundForOrderItems() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
            orderItemService.getByOrderId(orderId)
        );
        verify(orderRepository).existsById(orderId);
        verify(orderItemRepository, never()).findByOrderId(any());
    }

    @Test
    void shouldCreateOrderItemSuccessfully() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(productRepository.existsById(productId)).thenReturn(true);
        when(sellerRepository.existsById(sellerId)).thenReturn(true);
        when(orderItemMapper.toEntity(requestDto)).thenReturn(orderItem);
        when(orderItemRepository.save(orderItem)).thenReturn(orderItem);
        when(orderItemMapper.toDto(orderItem)).thenReturn(responseDto);

        OrderItemResponseDto result = orderItemService.create(requestDto);

        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(orderId);
        verify(orderRepository).existsById(orderId);
        verify(productRepository).existsById(productId);
        verify(sellerRepository).existsById(sellerId);
        verify(orderItemRepository).save(orderItem);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenCreatingOrderItemWithNonExistentOrder() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
            orderItemService.create(requestDto)
        );
        verify(orderRepository).existsById(orderId);
        verify(orderItemRepository, never()).save(any());
    }

    @Test
    void shouldUpdateOrderItemSuccessfully() {
        OrderItemId orderItemId = new OrderItemId(this.orderId, this.orderItemId);
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(productRepository.existsById(productId)).thenReturn(true);
        when(sellerRepository.existsById(sellerId)).thenReturn(true);
        when(orderItemRepository.findById(orderItemId)).thenReturn(Optional.of(orderItem));
        when(orderItemRepository.save(orderItem)).thenReturn(orderItem);
        when(orderItemMapper.toDto(orderItem)).thenReturn(responseDto);

        OrderItemResponseDto result = orderItemService.update(this.orderId, this.orderItemId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(orderId);
        verify(orderItemRepository).findById(orderItemId);
        verify(orderItemMapper).updateEntityFromDto(requestDto, orderItem);
        verify(orderItemRepository).save(orderItem);
    }

    @Test
    void shouldDeleteOrderItemSuccessfully() {
        OrderItemId orderItemId = new OrderItemId(this.orderId, this.orderItemId);
        when(orderItemRepository.existsById(orderItemId)).thenReturn(true);

        orderItemService.delete(this.orderId, this.orderItemId);

        verify(orderItemRepository).existsById(orderItemId);
        verify(orderItemRepository).deleteById(orderItemId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingNonExistentOrderItem() {
        OrderItemId orderItemId = new OrderItemId(this.orderId, this.orderItemId);
        when(orderItemRepository.existsById(orderItemId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
            orderItemService.delete(this.orderId, this.orderItemId)
        );
        verify(orderItemRepository).existsById(orderItemId);
        verify(orderItemRepository, never()).deleteById(any());
    }
}
