package com.marketplace.service.impl;

import com.marketplace.dto.request.LeadClosedRequestDto;
import com.marketplace.dto.response.LeadClosedResponseDto;
import com.marketplace.entity.LeadClosed;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.LeadClosedMapper;
import com.marketplace.repository.LeadClosedRepository;
import com.marketplace.repository.LeadQualifiedRepository;
import com.marketplace.repository.SellerRepository;
import com.marketplace.service.LeadClosedService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeadClosedServiceImpl implements LeadClosedService {

    private final LeadClosedRepository leadClosedRepository;
    private final LeadQualifiedRepository leadQualifiedRepository;
    private final SellerRepository sellerRepository;
    private final LeadClosedMapper leadClosedMapper;

    @Override
    public Page<LeadClosedResponseDto> list(Pageable pageable) {
        return leadClosedRepository.findAll(pageable)
                .map(this::enrichLeadClosedResponse);
    }

    @Override
    public LeadClosedResponseDto getById(UUID mqlId) {
        LeadClosed entity = leadClosedRepository.findById(mqlId)
                .orElseThrow(() -> new NotFoundException("LeadClosed not found: " + mqlId));
        return enrichLeadClosedResponse(entity);
    }

    @Override
    public List<LeadClosedResponseDto> getBySellerId(UUID sellerId) {
        return leadClosedRepository.findBySellerId(sellerId).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getBySdrId(String sdrId) {
        return leadClosedRepository.findBySdrId(sdrId).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getBySrId(String srId) {
        return leadClosedRepository.findBySrId(srId).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getByBusinessSegment(String businessSegment) {
        return leadClosedRepository.findByBusinessSegment(businessSegment).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getByLeadType(String leadType) {
        return leadClosedRepository.findByLeadType(leadType).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getByWonDateAfter(LocalDateTime date) {
        return leadClosedRepository.findByWonDateAfter(date).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getByWonDateBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return leadClosedRepository.findByWonDateBetween(startDate, endDate).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getLeadsWithCompany() {
        return leadClosedRepository.findByHasCompanyTrue().stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getLeadsWithGtin() {
        return leadClosedRepository.findByHasGtinTrue().stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public List<LeadClosedResponseDto> getByDeclaredMonthlyRevenueGreaterThan(BigDecimal revenue) {
        return leadClosedRepository.findByDeclaredMonthlyRevenueGreaterThan(revenue).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    public Map<String, BigDecimal> calculateTotalRevenueByBusinessSegment() {
        List<Object[]> results = leadClosedRepository.calculateTotalRevenueByBusinessSegment();
        Map<String, BigDecimal> revenueBySegment = new HashMap<>();
        
        for (Object[] result : results) {
            String segment = (String) result[0];
            BigDecimal revenue = (BigDecimal) result[1];
            revenueBySegment.put(segment, revenue);
        }
        
        return revenueBySegment;
    }

    @Override
    public Map<String, Long> countLeadsByBusinessType() {
        List<Object[]> results = leadClosedRepository.countLeadsByBusinessType();
        Map<String, Long> countByType = new HashMap<>();
        
        for (Object[] result : results) {
            String type = (String) result[0];
            Long count = (Long) result[1];
            countByType.put(type, count);
        }
        
        return countByType;
    }

    @Override
    public List<LeadClosedResponseDto> getBySellerIdAndWonDateBetween(UUID sellerId, LocalDateTime startDate, LocalDateTime endDate) {
        return leadClosedRepository.findBySellerIdAndWonDateBetween(sellerId, startDate, endDate).stream()
                .map(this::enrichLeadClosedResponse)
                .toList();
    }

    @Override
    @Transactional
    public LeadClosedResponseDto create(LeadClosedRequestDto request) {
        // Verify lead qualified exists
        leadQualifiedRepository.findById(request.getMqlId())
                .orElseThrow(() -> new NotFoundException("LeadQualified not found: " + request.getMqlId()));
        
        // Verify seller exists
        sellerRepository.findById(request.getSellerId())
                .orElseThrow(() -> new NotFoundException("Seller not found: " + request.getSellerId()));
        
        // Check if lead is already closed
        if (leadClosedRepository.findById(request.getMqlId()).isPresent()) {
            throw new IllegalStateException("Lead is already closed: " + request.getMqlId());
        }
        
        LeadClosed entity = leadClosedMapper.toEntity(request);
        LeadClosed saved = leadClosedRepository.save(entity);
        return enrichLeadClosedResponse(saved);
    }

    @Override
    @Transactional
    public LeadClosedResponseDto update(UUID mqlId, LeadClosedRequestDto request) {
        // Verify lead qualified exists
        leadQualifiedRepository.findById(request.getMqlId())
                .orElseThrow(() -> new NotFoundException("LeadQualified not found: " + request.getMqlId()));
        
        // Verify seller exists
        sellerRepository.findById(request.getSellerId())
                .orElseThrow(() -> new NotFoundException("Seller not found: " + request.getSellerId()));
        
        LeadClosed entity = leadClosedRepository.findById(mqlId)
                .orElseThrow(() -> new NotFoundException("LeadClosed not found: " + mqlId));
        
        // Check if trying to change the MQL ID to a different lead that is already closed
        if (!entity.getMqlId().equals(request.getMqlId()) && 
                leadClosedRepository.findById(request.getMqlId()).isPresent()) {
            throw new IllegalStateException("Lead is already closed: " + request.getMqlId());
        }
        
        leadClosedMapper.updateEntityFromDto(request, entity);
        LeadClosed saved = leadClosedRepository.save(entity);
        return enrichLeadClosedResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID mqlId) {
        LeadClosed entity = leadClosedRepository.findById(mqlId)
                .orElseThrow(() -> new NotFoundException("LeadClosed not found: " + mqlId));
        leadClosedRepository.delete(entity);
    }
    
    private LeadClosedResponseDto enrichLeadClosedResponse(LeadClosed entity) {
        LeadClosedResponseDto dto = leadClosedMapper.toDto(entity);
        
        // Enrich with seller information if available
        if (entity.getSeller() != null) {
            dto.setSellerCity(entity.getSeller().getSellerCity());
            dto.setSellerState(entity.getSeller().getSellerState());
        }
        
        return dto;
    }
} 