package com.marketplace.service;

import com.marketplace.dto.request.LeadQualifiedRequestDto;
import com.marketplace.dto.response.LeadQualifiedResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface LeadQualifiedService {
    Page<LeadQualifiedResponseDto> list(Pageable pageable);

    LeadQualifiedResponseDto getById(UUID mqlId);

    List<LeadQualifiedResponseDto> getByLandingPageId(String landingPageId);

    List<LeadQualifiedResponseDto> getByOrigin(String origin);

    List<LeadQualifiedResponseDto> getByFirstContactDateAfter(LocalDateTime date);

    List<LeadQualifiedResponseDto> getByFirstContactDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<LeadQualifiedResponseDto> getLeadsWithClosedDeals();

    List<LeadQualifiedResponseDto> getLeadsWithoutClosedDeals();

    Map<String, Long> countLeadsByOrigin();

    List<LeadQualifiedResponseDto> getByOriginAndDateRange(String origin, LocalDateTime startDate, LocalDateTime endDate);

    LeadQualifiedResponseDto create(LeadQualifiedRequestDto request);

    LeadQualifiedResponseDto update(UUID mqlId, LeadQualifiedRequestDto request);

    void delete(UUID mqlId);
} 