package com.marketplace.service;

import com.marketplace.dto.request.OrderReviewRequestDto;
import com.marketplace.dto.response.OrderReviewResponseDto;
import com.marketplace.entity.Order;
import com.marketplace.entity.OrderReview;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.OrderReviewMapper;
import com.marketplace.repository.OrderRepository;
import com.marketplace.repository.OrderReviewRepository;
import com.marketplace.service.impl.OrderReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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
class OrderReviewServiceImplTest {

    @Mock
    private OrderReviewRepository orderReviewRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderReviewMapper orderReviewMapper;

    @InjectMocks
    private OrderReviewServiceImpl orderReviewService;

    private UUID reviewId;
    private UUID orderId;
    private OrderReview orderReview;
    private OrderReviewRequestDto requestDto;
    private OrderReviewResponseDto responseDto;
    private Order order;
    private LocalDateTime testDate;

    @BeforeEach
    void setUp() {
        reviewId = UUID.randomUUID();
        orderId = UUID.randomUUID();
        testDate = LocalDateTime.now();

        order = Order.builder()
                .orderId(orderId)
                .orderStatus("DELIVERED")
                .build();

        orderReview = OrderReview.builder()
                .reviewId(reviewId)
                .orderId(orderId)
                .reviewScore(5)
                .reviewCommentTitle("Great product")
                .reviewCommentMessage("Very satisfied with the purchase")
                .reviewCreationDate(testDate)
                .order(order)
                .build();

        requestDto = OrderReviewRequestDto.builder()
                .orderId(orderId)
                .reviewScore(5)
                .reviewCommentTitle("Great product")
                .reviewCommentMessage("Very satisfied with the purchase")
                .reviewCreationDate(testDate)
                .build();

        responseDto = OrderReviewResponseDto.builder()
                .reviewId(reviewId)
                .orderId(orderId)
                .reviewScore(5)
                .reviewCommentTitle("Great product")
                .reviewCommentMessage("Very satisfied with the purchase")
                .reviewCreationDate(testDate)
                .orderStatus("DELIVERED")
                .build();
    }

    @Test
    void shouldReturnPageOfOrderReviewsWhenListing() {
        Pageable pageable = PageRequest.of(0, 10);
        List<OrderReview> orderReviews = List.of(orderReview);
        Page<OrderReview> page = new PageImpl<>(orderReviews, pageable, orderReviews.size());

        when(orderReviewRepository.findAll(pageable)).thenReturn(page);
        when(orderReviewMapper.toDto(any(OrderReview.class))).thenReturn(responseDto);

        Page<OrderReviewResponseDto> result = orderReviewService.list(pageable);

        assertThat(result).isNotEmpty();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0)).isEqualTo(responseDto);
        verify(orderReviewRepository).findAll(pageable);
    }

    @Test
    void shouldReturnOrderReviewWhenFoundById() {
        when(orderReviewRepository.findById(reviewId)).thenReturn(Optional.of(orderReview));
        when(orderReviewMapper.toDto(orderReview)).thenReturn(responseDto);

        OrderReviewResponseDto result = orderReviewService.getById(reviewId);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(orderReviewRepository).findById(reviewId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderReviewNotFoundById() {
        when(orderReviewRepository.findById(reviewId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderReviewService.getById(reviewId));
        verify(orderReviewRepository).findById(reviewId);
    }

    @Test
    void shouldReturnOrderReviewWhenFoundByOrderId() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderReviewRepository.findByOrderId(orderId)).thenReturn(Optional.of(orderReview));
        when(orderReviewMapper.toDto(orderReview)).thenReturn(responseDto);

        Optional<OrderReviewResponseDto> result = orderReviewService.getByOrderId(orderId);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(responseDto);
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository).findByOrderId(orderId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOrderNotFoundForReview() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> orderReviewService.getByOrderId(orderId));
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository, never()).findByOrderId(any());
    }

    @Test
    void shouldReturnOrderReviewsByScore() {
        Integer score = 5;
        List<OrderReview> reviews = List.of(orderReview);

        when(orderReviewRepository.findByReviewScore(score)).thenReturn(reviews);
        when(orderReviewMapper.toDto(orderReview)).thenReturn(responseDto);

        List<OrderReviewResponseDto> result = orderReviewService.getByReviewScore(score);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(orderReviewRepository).findByReviewScore(score);
    }

    @Test
    void shouldReturnOrderReviewsWithScoreGreaterThanOrEqual() {
        Integer score = 4;
        List<OrderReview> reviews = List.of(orderReview);

        when(orderReviewRepository.findByReviewScoreGreaterThanEqual(score)).thenReturn(reviews);
        when(orderReviewMapper.toDto(orderReview)).thenReturn(responseDto);

        List<OrderReviewResponseDto> result = orderReviewService.getByReviewScoreGreaterThanEqual(score);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(orderReviewRepository).findByReviewScoreGreaterThanEqual(score);
    }

    @Test
    void shouldReturnOrderReviewsCreatedAfterDate() {
        LocalDateTime date = testDate.minusDays(1);
        List<OrderReview> reviews = List.of(orderReview);

        when(orderReviewRepository.findByReviewCreationDateAfter(date)).thenReturn(reviews);
        when(orderReviewMapper.toDto(orderReview)).thenReturn(responseDto);

        List<OrderReviewResponseDto> result = orderReviewService.getByReviewCreationDateAfter(date);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(orderReviewRepository).findByReviewCreationDateAfter(date);
    }

    @Test
    void shouldCalculateAverageReviewScore() {
        Double averageScore = 4.5;
        when(orderReviewRepository.calculateAverageReviewScore()).thenReturn(averageScore);

        Double result = orderReviewService.calculateAverageReviewScore();

        assertThat(result).isEqualTo(averageScore);
        verify(orderReviewRepository).calculateAverageReviewScore();
    }

    @Test
    void shouldCreateOrderReviewSuccessfully() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderReviewRepository.findByOrderId(orderId)).thenReturn(Optional.empty());
        when(orderReviewMapper.toEntity(requestDto)).thenReturn(orderReview);
        when(orderReviewRepository.save(orderReview)).thenReturn(orderReview);
        when(orderReviewMapper.toDto(orderReview)).thenReturn(responseDto);

        OrderReviewResponseDto result = orderReviewService.create(requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository).findByOrderId(orderId);
        verify(orderReviewMapper).toEntity(requestDto);
        verify(orderReviewRepository).save(orderReview);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenCreatingReviewForNonExistentOrder() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> orderReviewService.create(requestDto));
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository, never()).findByOrderId(any());
        verify(orderReviewMapper, never()).toEntity(any());
        verify(orderReviewRepository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenReviewAlreadyExists() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderReviewRepository.findByOrderId(orderId)).thenReturn(Optional.of(orderReview));

        assertThrows(IllegalStateException.class, () -> orderReviewService.create(requestDto));
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository).findByOrderId(orderId);
        verify(orderReviewMapper, never()).toEntity(any());
        verify(orderReviewRepository, never()).save(any());
    }

    @Test
    void shouldUpdateOrderReviewSuccessfully() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderReviewRepository.findById(reviewId)).thenReturn(Optional.of(orderReview));
        when(orderReviewRepository.save(orderReview)).thenReturn(orderReview);
        when(orderReviewMapper.toDto(orderReview)).thenReturn(responseDto);

        OrderReviewResponseDto result = orderReviewService.update(reviewId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository).findById(reviewId);
        verify(orderReviewMapper).updateEntityFromDto(requestDto, orderReview);
        verify(orderReviewRepository).save(orderReview);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingNonExistentReview() {
        when(orderRepository.existsById(orderId)).thenReturn(true);
        when(orderReviewRepository.findById(reviewId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderReviewService.update(reviewId, requestDto));
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository).findById(reviewId);
        verify(orderReviewMapper, never()).updateEntityFromDto(any(), any());
        verify(orderReviewRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingReviewForNonExistentOrder() {
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> orderReviewService.update(reviewId, requestDto));
        verify(orderRepository).existsById(orderId);
        verify(orderReviewRepository, never()).findById(any());
        verify(orderReviewMapper, never()).updateEntityFromDto(any(), any());
        verify(orderReviewRepository, never()).save(any());
    }

    @Test
    void shouldDeleteOrderReviewSuccessfully() {
        when(orderReviewRepository.existsById(reviewId)).thenReturn(true);

        orderReviewService.delete(reviewId);

        verify(orderReviewRepository).existsById(reviewId);
        verify(orderReviewRepository).deleteById(reviewId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingNonExistentReview() {
        when(orderReviewRepository.existsById(reviewId)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> orderReviewService.delete(reviewId));
        verify(orderReviewRepository).existsById(reviewId);
        verify(orderReviewRepository, never()).deleteById(any());
    }
}
