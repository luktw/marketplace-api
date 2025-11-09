package com.marketplace.service.impl;

import com.marketplace.dto.request.SellerRequestDto;
import com.marketplace.dto.response.SellerResponseDto;
import com.marketplace.entity.Seller;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.SellerMapper;
import com.marketplace.repository.SellerRepository;
import com.marketplace.service.SellerService;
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
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellerRepository;
    private final SellerMapper sellerMapper;

    @Override
    public Page<SellerResponseDto> list(Pageable pageable) {
        return sellerRepository.findAll(pageable)
                .map(this::enrichSellerResponse);
    }

    @Override
    public SellerResponseDto getById(UUID sellerId) {
        Seller entity = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new NotFoundException("Seller not found: " + sellerId));
        return enrichSellerResponse(entity);
    }

    @Override
    public List<SellerResponseDto> getByState(String state) {
        return sellerRepository.findBySellerState(state).stream()
                .map(this::enrichSellerResponse)
                .toList();
    }

    @Override
    public List<SellerResponseDto> getByCity(String city) {
        return sellerRepository.findBySellerCity(city).stream()
                .map(this::enrichSellerResponse)
                .toList();
    }

    @Override
    public List<SellerResponseDto> getByZipCodePrefix(String zipCodePrefix) {
        return sellerRepository.findBySellerZipCodePrefix(zipCodePrefix).stream()
                .map(this::enrichSellerResponse)
                .toList();
    }

    @Override
    public List<SellerResponseDto> getByStateAndCity(String state, String city) {
        return sellerRepository.findByStateAndCity(state, city).stream()
                .map(this::enrichSellerResponse)
                .toList();
    }

    @Override
    public List<SellerResponseDto> getSellersWithOrders() {
        return sellerRepository.findSellersWithOrders().stream()
                .map(this::enrichSellerResponse)
                .toList();
    }

    @Override
    public Long countByState(String state) {
        return sellerRepository.countByState(state);
    }

    @Override
    @Transactional
    public SellerResponseDto create(SellerRequestDto request) {
        Seller entity = sellerMapper.toEntity(request);
        Seller saved = sellerRepository.save(entity);
        return enrichSellerResponse(saved);
    }

    @Override
    @Transactional
    public SellerResponseDto update(UUID sellerId, SellerRequestDto request) {
        Seller entity = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new NotFoundException("Seller not found: " + sellerId));
        
        sellerMapper.updateEntityFromDto(request, entity);
        Seller saved = sellerRepository.save(entity);
        return enrichSellerResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID sellerId) {
        if (!sellerRepository.existsById(sellerId)) {
            throw new NotFoundException("Seller not found: " + sellerId);
        }
        sellerRepository.deleteById(sellerId);
    }
    
    private SellerResponseDto enrichSellerResponse(Seller entity) {
        SellerResponseDto baseDto = sellerMapper.toDto(entity);
        
        // Add order count if available
        int orderCount = (entity.getOrderItems() != null) ? entity.getOrderItems().size() : 0;
        
        return new SellerResponseDto(
                baseDto.sellerId(),
                baseDto.sellerZipCodePrefix(),
                baseDto.sellerCity(),
                baseDto.sellerState(),
                orderCount
        );
    }
} 