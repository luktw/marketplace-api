package com.marketplace.service.impl;

import com.marketplace.dto.request.LeadQualifiedRequestDto;
import com.marketplace.dto.response.LeadQualifiedResponseDto;
import com.marketplace.entity.LeadQualified;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.LeadQualifiedMapper;
import com.marketplace.repository.LeadQualifiedRepository;
import com.marketplace.service.LeadQualifiedService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeadQualifiedServiceImpl implements LeadQualifiedService {

    private final LeadQualifiedRepository leadQualifiedRepository;
    private final LeadQualifiedMapper leadQualifiedMapper;

    @Override
    public Page<LeadQualifiedResponseDto> list(Pageable pageable) {
        return leadQualifiedRepository.findAll(pageable)
                .map(this::enrichLeadQualifiedResponse);
    }

    @Override
    public LeadQualifiedResponseDto getById(UUID mqlId) {
        LeadQualified entity = leadQualifiedRepository.findById(mqlId)
                .orElseThrow(() -> new NotFoundException("LeadQualified not found: " + mqlId));
        return enrichLeadQualifiedResponse(entity);
    }

    @Override
    public List<LeadQualifiedResponseDto> getByLandingPageId(String landingPageId) {
        return leadQualifiedRepository.findByLandingPageId(landingPageId).stream()
                .map(this::enrichLeadQualifiedResponse)
                .toList();
    }

    @Override
    public List<LeadQualifiedResponseDto> getByOrigin(String origin) {
        return leadQualifiedRepository.findByOrigin(origin).stream()
                .map(this::enrichLeadQualifiedResponse)
                .toList();
    }

    @Override
    public List<LeadQualifiedResponseDto> getByFirstContactDateAfter(LocalDateTime date) {
        return leadQualifiedRepository.findByFirstContactDateAfter(date).stream()
                .map(this::enrichLeadQualifiedResponse)
                .toList();
    }

    @Override
    public List<LeadQualifiedResponseDto> getByFirstContactDateBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return leadQualifiedRepository.findByFirstContactDateBetween(startDate, endDate).stream()
                .map(this::enrichLeadQualifiedResponse)
                .toList();
    }

    @Override
    public List<LeadQualifiedResponseDto> getLeadsWithClosedDeals() {
        return leadQualifiedRepository.findLeadsWithClosedDeals().stream()
                .map(this::enrichLeadQualifiedResponse)
                .toList();
    }

    @Override
    public List<LeadQualifiedResponseDto> getLeadsWithoutClosedDeals() {
        return leadQualifiedRepository.findLeadsWithoutClosedDeals().stream()
                .map(this::enrichLeadQualifiedResponse)
                .toList();
    }

    @Override
    public Map<String, Long> countLeadsByOrigin() {
        List<Object[]> results = leadQualifiedRepository.countLeadsByOrigin();
        Map<String, Long> countByOrigin = new HashMap<>();
        
        for (Object[] result : results) {
            String origin = (String) result[0];
            Long count = (Long) result[1];
            countByOrigin.put(origin, count);
        }
        
        return countByOrigin;
    }

    @Override
    public List<LeadQualifiedResponseDto> getByOriginAndDateRange(String origin, LocalDateTime startDate, LocalDateTime endDate) {
        return leadQualifiedRepository.findByOriginAndDateRange(origin, startDate, endDate).stream()
                .map(this::enrichLeadQualifiedResponse)
                .toList();
    }

    @Override
    @Transactional
    public LeadQualifiedResponseDto create(LeadQualifiedRequestDto request) {
        LeadQualified entity = leadQualifiedMapper.toEntity(request);
        LeadQualified saved = leadQualifiedRepository.save(entity);
        return enrichLeadQualifiedResponse(saved);
    }

    @Override
    @Transactional
    public LeadQualifiedResponseDto update(UUID mqlId, LeadQualifiedRequestDto request) {
        LeadQualified entity = leadQualifiedRepository.findById(mqlId)
                .orElseThrow(() -> new NotFoundException("LeadQualified not found: " + mqlId));
        
        leadQualifiedMapper.updateEntityFromDto(request, entity);
        LeadQualified saved = leadQualifiedRepository.save(entity);
        return enrichLeadQualifiedResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID mqlId) {
        LeadQualified entity = leadQualifiedRepository.findById(mqlId)
                .orElseThrow(() -> new NotFoundException("LeadQualified not found: " + mqlId));
        leadQualifiedRepository.delete(entity);
    }
    
    private LeadQualifiedResponseDto enrichLeadQualifiedResponse(LeadQualified entity) {
        LeadQualifiedResponseDto dto = leadQualifiedMapper.toDto(entity);
        
        // Add closed deals count if available
        if (entity.getLeadsClosed() != null) {
            dto.setClosedDealsCount(entity.getLeadsClosed().size());
        } else {
            dto.setClosedDealsCount(0);
        }
        
        return dto;
    }
} 