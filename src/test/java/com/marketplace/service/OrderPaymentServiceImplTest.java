package com.marketplace.service;

import com.marketplace.dto.request.OrderPaymentRequestDto;
import com.marketplace.dto.response.OrderPaymentResponseDto;
import com.marketplace.entity.Order;
import com.marketplace.entity.OrderPayment;
import com.marketplace.entity.OrderPayment.OrderPaymentId;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.OrderPaymentMapper;
import com.marketplace.repository.OrderPaymentRepository;
import com.marketplace.repository.OrderRepository;
import com.marketplace.service.impl.OrderPaymentServiceImpl;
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
class OrderPaymentServiceImplTest {

    @Mock
    private OrderPaymentRepository orderPaymentRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderPaymentMapper orderPaymentMapper;

    @InjectMocks
    private OrderPaymentServiceImpl orderPaymentService;

    private UUID orderId;
    private Integer paymentSequential;
    private OrderPayment orderPayment;
    private OrderPaymentRequestDto requestDto;
    private OrderPaymentResponseDto responseDto;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        paymentSequential = 1;

        orderPayment = OrderPayment.builder()
                .orderId(orderId)
                .paymentSequential(paymentSequential)
                .paymentType("credit_card")
                .paymentInstallments(3)
                .paymentValue(new BigDecimal("150.00"))
                .build();

        requestDto = OrderPaymentRequestDto.builder()
                .orderId(orderId)
                .paymentSequential(paymentSequential)
                .paymentType("credit_card")
                .paymentInstallments(3)
                .paymentValue(new BigDecimal("150.00"))
                .build();

        responseDto = new OrderPaymentResponseDto(
                orderId,
                paymentSequential,
                "credit_card",
                3,
                new BigDecimal("150.00"),
                "PENDING"
        );
    }

    @Test
    void shouldReturnPageOfOrderPaymentsWhenListing() {
        Pageable pageable = Pageable.unpaged();
        Page<OrderPayment> page = new PageImpl<>(List.of(orderPayment));
        when(orderPaymentRepository.findAll(pageable)).thenReturn(page);
        when(orderPaymentMapper.toDto(any(OrderPayment.class))).thenReturn(responseDto);

        Page<OrderPaymentResponseDto> result = orderPaymentService.list(pageable);

        assertThat(result).isNotEmpty();
        assertThat(result.getContent().get(0).orderId()).isEqualTo(orderId);
        verify(orderPaymentRepository).findAll(pageable);
    }

    @Test
    void shouldReturnOrderPaymentWhenFoundById() {
        OrderPaymentId orderPaymentId = new OrderPaymentId(orderId, paymentSequential);
        when(orderPaymentRepository.findById(orderPaymentId)).thenReturn(Optional.of(orderPayment));
        when(orderPaymentMapper.toDto(orderPayment)).thenReturn(responseDto);

        OrderPaymentResponseDto result = orderPaymentService.getById(orderId, paymentSequential);

        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(orderId);
        assertThat(result.paymentSequential()).isEqualTo(paymentSequential);
        verify(orderPaymentRepository).findById(orderPaymentId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderPaymentNotFoundById() {
        OrderPaymentId orderPaymentId = new OrderPaymentId(orderId, paymentSequential);
        when(orderPaymentRepository.findById(orderPaymentId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
            orderPaymentService.getById(orderId, paymentSequential)
        );
        verify(orderPaymentRepository).findById(orderPaymentId);
    }

    @Test
    void shouldReturnOrderPaymentsWhenFoundByOrderId() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderPaymentRepository.findByOrderId(orderId)).thenReturn(List.of(orderPayment));
        when(orderPaymentMapper.toDto(orderPayment)).thenReturn(responseDto);

        List<OrderPaymentResponseDto> result = orderPaymentService.getByOrderId(orderId);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).orderId()).isEqualTo(orderId);
        verify(orderRepository).existsById(orderId);
        verify(orderPaymentRepository).findByOrderId(orderId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderNotFoundForPayments() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
            orderPaymentService.getByOrderId(orderId)
        );
        verify(orderRepository).existsById(orderId);
        verify(orderPaymentRepository, never()).findByOrderId(any());
    }

    @Test
    void shouldReturnOrderPaymentsByPaymentType() {
        String paymentType = "credit_card";
        when(orderPaymentRepository.findByPaymentType(paymentType)).thenReturn(List.of(orderPayment));
        when(orderPaymentMapper.toDto(orderPayment)).thenReturn(responseDto);

        List<OrderPaymentResponseDto> result = orderPaymentService.getByPaymentType(paymentType);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).paymentType()).isEqualTo(paymentType);
        verify(orderPaymentRepository).findByPaymentType(paymentType);
    }

    @Test
    void shouldReturnTotalPaymentValueForOrder() {
        BigDecimal expectedTotal = new BigDecimal("150.00");
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderPaymentRepository.findTotalPaymentValueByOrderId(orderId)).thenReturn(expectedTotal);

        BigDecimal result = orderPaymentService.getTotalPaymentValueByOrderId(orderId);

        assertThat(result).isEqualTo(expectedTotal);
        verify(orderRepository).existsById(orderId);
        verify(orderPaymentRepository).findTotalPaymentValueByOrderId(orderId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderNotFoundForTotalPaymentValue() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
            orderPaymentService.getTotalPaymentValueByOrderId(orderId)
        );
        verify(orderRepository).existsById(orderId);
        verify(orderPaymentRepository, never()).findTotalPaymentValueByOrderId(any());
    }

    @Test
    void shouldCreateOrderPaymentSuccessfully() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderPaymentMapper.toEntity(requestDto)).thenReturn(orderPayment);
        when(orderPaymentRepository.save(orderPayment)).thenReturn(orderPayment);
        when(orderPaymentMapper.toDto(orderPayment)).thenReturn(responseDto);

        OrderPaymentResponseDto result = orderPaymentService.create(requestDto);

        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(orderId);
        verify(orderRepository).existsById(orderId);
        verify(orderPaymentRepository).save(orderPayment);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenCreatingPaymentForNonExistentOrder() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
            orderPaymentService.create(requestDto)
        );
        verify(orderRepository).existsById(orderId);
        verify(orderPaymentRepository, never()).save(any());
    }

    @Test
    void shouldUpdateOrderPaymentSuccessfully() {
        OrderPaymentId orderPaymentId = new OrderPaymentId(orderId, paymentSequential);
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderPaymentRepository.findById(orderPaymentId)).thenReturn(Optional.of(orderPayment));
        when(orderPaymentRepository.save(orderPayment)).thenReturn(orderPayment);
        when(orderPaymentMapper.toDto(orderPayment)).thenReturn(responseDto);

        OrderPaymentResponseDto result = orderPaymentService.update(orderId, paymentSequential, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.orderId()).isEqualTo(orderId);
        verify(orderPaymentRepository).findById(orderPaymentId);
        verify(orderPaymentMapper).updateEntityFromDto(requestDto, orderPayment);
        verify(orderPaymentRepository).save(orderPayment);
    }

    @Test
    void shouldDeleteOrderPaymentSuccessfully() {
        OrderPaymentId orderPaymentId = new OrderPaymentId(orderId, paymentSequential);
        when(orderPaymentRepository.existsById(orderPaymentId)).thenReturn(true);

        orderPaymentService.delete(orderId, paymentSequential);

        verify(orderPaymentRepository).existsById(orderPaymentId);
        verify(orderPaymentRepository).deleteById(orderPaymentId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingNonExistentOrderPayment() {
        OrderPaymentId orderPaymentId = new OrderPaymentId(orderId, paymentSequential);
        when(orderPaymentRepository.existsById(orderPaymentId)).thenReturn(false);

        assertThrows(NotFoundException.class, () ->
            orderPaymentService.delete(orderId, paymentSequential)
        );
        verify(orderPaymentRepository).existsById(orderPaymentId);
        verify(orderPaymentRepository, never()).deleteById(any());
    }

    @Test
    void shouldEnrichOrderPaymentResponseWithOrderStatus() {
        Order order = Order.builder()
                .orderId(orderId)
                .orderStatus("delivered")
                .build();
        orderPayment.setOrder(order);

        OrderPaymentResponseDto dto = new OrderPaymentResponseDto(
                orderId,
                paymentSequential,
                "CREDIT_CARD",
                1,
                new BigDecimal("100.00"),
                "delivered"
        );
        when(orderPaymentRepository.findById(any(OrderPaymentId.class))).thenReturn(Optional.of(orderPayment));
        when(orderPaymentMapper.toDto(orderPayment)).thenReturn(dto);

        OrderPaymentResponseDto result = orderPaymentService.getById(orderId, paymentSequential);

        assertThat(result.orderStatus()).isEqualTo("delivered");
    }
}
