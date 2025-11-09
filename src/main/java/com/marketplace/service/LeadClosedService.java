package com.marketplace.service;

import com.marketplace.dto.request.LeadClosedRequestDto;
import com.marketplace.dto.response.LeadClosedResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface LeadClosedService {
    Page<LeadClosedResponseDto> list(Pageable pageable);

    LeadClosedResponseDto getById(UUID mqlId);

    List<LeadClosedResponseDto> getBySellerId(UUID sellerId);

    List<LeadClosedResponseDto> getBySdrId(String sdrId);

    List<LeadClosedResponseDto> getBySrId(String srId);

    List<LeadClosedResponseDto> getByBusinessSegment(String businessSegment);

    List<LeadClosedResponseDto> getByLeadType(String leadType);

    List<LeadClosedResponseDto> getByWonDateAfter(LocalDateTime date);

    List<LeadClosedResponseDto> getByWonDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<LeadClosedResponseDto> getLeadsWithCompany();

    List<LeadClosedResponseDto> getLeadsWithGtin();

    List<LeadClosedResponseDto> getByDeclaredMonthlyRevenueGreaterThan(BigDecimal revenue);

    Map<String, BigDecimal> calculateTotalRevenueByBusinessSegment();

    Map<String, Long> countLeadsByBusinessType();

    List<LeadClosedResponseDto> getBySellerIdAndWonDateBetween(UUID sellerId, LocalDateTime startDate, LocalDateTime endDate);

    LeadClosedResponseDto create(LeadClosedRequestDto request);

    LeadClosedResponseDto update(UUID mqlId, LeadClosedRequestDto request);

    void delete(UUID mqlId);
} 