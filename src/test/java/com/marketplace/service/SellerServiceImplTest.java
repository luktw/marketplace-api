package com.marketplace.service;

import com.marketplace.dto.request.SellerRequestDto;
import com.marketplace.dto.response.SellerResponseDto;
import com.marketplace.entity.OrderItem;
import com.marketplace.entity.Seller;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.SellerMapper;
import com.marketplace.repository.SellerRepository;
import com.marketplace.service.impl.SellerServiceImpl;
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

import java.util.ArrayList;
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
class SellerServiceImplTest {

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private SellerMapper sellerMapper;

    @InjectMocks
    private SellerServiceImpl sellerService;

    private UUID sellerId;
    private Seller seller;
    private SellerRequestDto requestDto;
    private SellerResponseDto responseDto;
    private List<OrderItem> orderItems;

    @BeforeEach
    void setUp() {
        sellerId = UUID.randomUUID();
        orderItems = new ArrayList<>();
        orderItems.add(OrderItem.builder().build());
        orderItems.add(OrderItem.builder().build());

        seller = Seller.builder()
                .sellerId(sellerId)
                .sellerZipCodePrefix("01310")
                .sellerCity("São Paulo")
                .sellerState("SP")
                .orderItems(orderItems)
                .build();

        requestDto = new SellerRequestDto(
            "01310",
            "São Paulo",
            "SP"
        );

        responseDto = new SellerResponseDto(
                sellerId,
                "01310",
                "São Paulo",
                "SP",
                2
        );
    }

    @Test
    void shouldReturnPageOfSellersWhenListing() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Seller> sellers = List.of(seller);
        Page<Seller> page = new PageImpl<>(sellers, pageable, sellers.size());

        when(sellerRepository.findAll(pageable)).thenReturn(page);
        when(sellerMapper.toDto(any(Seller.class))).thenReturn(responseDto);

        Page<SellerResponseDto> result = sellerService.list(pageable);

        assertThat(result).isNotEmpty();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0)).isEqualTo(responseDto);
        verify(sellerRepository).findAll(pageable);
    }

    @Test
    void shouldReturnSellerWhenFoundById() {
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        SellerResponseDto result = sellerService.getById(sellerId);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(sellerRepository).findById(sellerId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenSellerNotFoundById() {
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> sellerService.getById(sellerId));
        verify(sellerRepository).findById(sellerId);
    }

    @Test
    void shouldReturnSellersByState() {
        String state = "SP";
        List<Seller> sellers = List.of(seller);

        when(sellerRepository.findBySellerState(state)).thenReturn(sellers);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        List<SellerResponseDto> result = sellerService.getByState(state);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(sellerRepository).findBySellerState(state);
    }

    @Test
    void shouldReturnSellersByCity() {
        String city = "São Paulo";
        List<Seller> sellers = List.of(seller);

        when(sellerRepository.findBySellerCity(city)).thenReturn(sellers);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        List<SellerResponseDto> result = sellerService.getByCity(city);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(sellerRepository).findBySellerCity(city);
    }

    @Test
    void shouldReturnSellersByZipCodePrefix() {
        String zipCodePrefix = "01310";
        List<Seller> sellers = List.of(seller);

        when(sellerRepository.findBySellerZipCodePrefix(zipCodePrefix)).thenReturn(sellers);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        List<SellerResponseDto> result = sellerService.getByZipCodePrefix(zipCodePrefix);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(sellerRepository).findBySellerZipCodePrefix(zipCodePrefix);
    }

    @Test
    void shouldReturnSellersByStateAndCity() {
        String state = "SP";
        String city = "São Paulo";
        List<Seller> sellers = List.of(seller);

        when(sellerRepository.findByStateAndCity(state, city)).thenReturn(sellers);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        List<SellerResponseDto> result = sellerService.getByStateAndCity(state, city);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(sellerRepository).findByStateAndCity(state, city);
    }

    @Test
    void shouldReturnSellersWithOrders() {
        List<Seller> sellers = List.of(seller);

        when(sellerRepository.findSellersWithOrders()).thenReturn(sellers);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        List<SellerResponseDto> result = sellerService.getSellersWithOrders();

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(sellerRepository).findSellersWithOrders();
    }

    @Test
    void shouldCountSellersByState() {
        String state = "SP";
        Long count = 5L;
        when(sellerRepository.countByState(state)).thenReturn(count);

        Long result = sellerService.countByState(state);

        assertThat(result).isEqualTo(count);
        verify(sellerRepository).countByState(state);
    }

    @Test
    void shouldCreateSellerSuccessfully() {
        when(sellerMapper.toEntity(requestDto)).thenReturn(seller);
        when(sellerRepository.save(seller)).thenReturn(seller);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        SellerResponseDto result = sellerService.create(requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(sellerMapper).toEntity(requestDto);
        verify(sellerRepository).save(seller);
    }

    @Test
    void shouldUpdateSellerSuccessfully() {
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.of(seller));
        when(sellerRepository.save(seller)).thenReturn(seller);
        when(sellerMapper.toDto(seller)).thenReturn(responseDto);

        SellerResponseDto result = sellerService.update(sellerId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(sellerRepository).findById(sellerId);
        verify(sellerMapper).updateEntityFromDto(requestDto, seller);
        verify(sellerRepository).save(seller);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingNonExistentSeller() {
        when(sellerRepository.findById(sellerId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> sellerService.update(sellerId, requestDto));
        verify(sellerRepository).findById(sellerId);
        verify(sellerMapper, never()).updateEntityFromDto(any(), any());
        verify(sellerRepository, never()).save(any());
    }

    @Test
    void shouldDeleteSellerSuccessfully() {
        when(sellerRepository.existsById(sellerId)).thenReturn(true);

        sellerService.delete(sellerId);

        verify(sellerRepository).existsById(sellerId);
        verify(sellerRepository).deleteById(sellerId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingNonExistentSeller() {
        when(sellerRepository.existsById(sellerId)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> sellerService.delete(sellerId));
        verify(sellerRepository).existsById(sellerId);
        verify(sellerRepository, never()).deleteById(any());
    }
}
