package com.marketplace.service;

import com.marketplace.dto.request.LeadQualifiedRequestDto;
import com.marketplace.dto.response.LeadQualifiedResponseDto;
import com.marketplace.entity.LeadClosed;
import com.marketplace.entity.LeadQualified;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.LeadQualifiedMapper;
import com.marketplace.repository.LeadQualifiedRepository;
import com.marketplace.service.impl.LeadQualifiedServiceImpl;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeadQualifiedServiceImplTest {

    @Mock
    private LeadQualifiedRepository leadQualifiedRepository;

    @Mock
    private LeadQualifiedMapper leadQualifiedMapper;

    @InjectMocks
    private LeadQualifiedServiceImpl leadQualifiedService;

    private UUID mqlId;
    private LeadQualified leadQualified;
    private LeadQualifiedRequestDto requestDto;
    private LeadQualifiedResponseDto responseDto;
    private LocalDateTime testDate;
    private List<LeadClosed> leadsClosed;

    @BeforeEach
    void setUp() {
        mqlId = UUID.randomUUID();
        testDate = LocalDateTime.now();
        leadsClosed = new ArrayList<>();
        leadsClosed.add(LeadClosed.builder().build());
        leadsClosed.add(LeadClosed.builder().build());

        leadQualified = LeadQualified.builder()
                .mqlId(mqlId)
                .firstContactDate(testDate)
                .landingPageId("landing-page-123")
                .origin("organic")
                .leadsClosed(leadsClosed)
                .build();

        requestDto = LeadQualifiedRequestDto.builder()
                .firstContactDate(testDate)
                .landingPageId("landing-page-123")
                .origin("organic")
                .build();

        responseDto = LeadQualifiedResponseDto.builder()
                .mqlId(mqlId)
                .firstContactDate(testDate)
                .landingPageId("landing-page-123")
                .origin("organic")
                .closedDealsCount(2)
                .build();
    }

    @Test
    void shouldReturnPageOfLeadQualifiedWhenListing() {
        Pageable pageable = PageRequest.of(0, 10);
        List<LeadQualified> leads = List.of(leadQualified);
        Page<LeadQualified> page = new PageImpl<>(leads, pageable, leads.size());

        when(leadQualifiedRepository.findAll(pageable)).thenReturn(page);
        when(leadQualifiedMapper.toDto(any(LeadQualified.class))).thenReturn(responseDto);

        Page<LeadQualifiedResponseDto> result = leadQualifiedService.list(pageable);

        assertThat(result).isNotEmpty();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findAll(pageable);
    }

    @Test
    void shouldReturnLeadQualifiedWhenFoundById() {
        when(leadQualifiedRepository.findById(mqlId)).thenReturn(Optional.of(leadQualified));
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        LeadQualifiedResponseDto result = leadQualifiedService.getById(mqlId);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findById(mqlId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenLeadQualifiedNotFoundById() {
        when(leadQualifiedRepository.findById(mqlId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> leadQualifiedService.getById(mqlId));
        verify(leadQualifiedRepository).findById(mqlId);
    }

    @Test
    void shouldReturnLeadQualifiedByLandingPageId() {
        String landingPageId = "landing-page-123";
        List<LeadQualified> leads = List.of(leadQualified);

        when(leadQualifiedRepository.findByLandingPageId(landingPageId)).thenReturn(leads);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        List<LeadQualifiedResponseDto> result = leadQualifiedService.getByLandingPageId(landingPageId);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findByLandingPageId(landingPageId);
    }

    @Test
    void shouldReturnLeadQualifiedByOrigin() {
        String origin = "organic";
        List<LeadQualified> leads = List.of(leadQualified);

        when(leadQualifiedRepository.findByOrigin(origin)).thenReturn(leads);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        List<LeadQualifiedResponseDto> result = leadQualifiedService.getByOrigin(origin);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findByOrigin(origin);
    }

    @Test
    void shouldReturnLeadQualifiedByFirstContactDateAfter() {
        LocalDateTime date = testDate.minusDays(1);
        List<LeadQualified> leads = List.of(leadQualified);

        when(leadQualifiedRepository.findByFirstContactDateAfter(date)).thenReturn(leads);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        List<LeadQualifiedResponseDto> result = leadQualifiedService.getByFirstContactDateAfter(date);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findByFirstContactDateAfter(date);
    }

    @Test
    void shouldReturnLeadQualifiedByFirstContactDateBetween() {
        LocalDateTime startDate = testDate.minusDays(1);
        LocalDateTime endDate = testDate.plusDays(1);
        List<LeadQualified> leads = List.of(leadQualified);

        when(leadQualifiedRepository.findByFirstContactDateBetween(startDate, endDate)).thenReturn(leads);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        List<LeadQualifiedResponseDto> result = leadQualifiedService.getByFirstContactDateBetween(startDate, endDate);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findByFirstContactDateBetween(startDate, endDate);
    }

    @Test
    void shouldReturnLeadsWithClosedDeals() {
        List<LeadQualified> leads = List.of(leadQualified);

        when(leadQualifiedRepository.findLeadsWithClosedDeals()).thenReturn(leads);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        List<LeadQualifiedResponseDto> result = leadQualifiedService.getLeadsWithClosedDeals();

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findLeadsWithClosedDeals();
    }

    @Test
    void shouldReturnLeadsWithoutClosedDeals() {
        List<LeadQualified> leads = List.of(leadQualified);

        when(leadQualifiedRepository.findLeadsWithoutClosedDeals()).thenReturn(leads);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        List<LeadQualifiedResponseDto> result = leadQualifiedService.getLeadsWithoutClosedDeals();

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findLeadsWithoutClosedDeals();
    }

    @Test
    void shouldCountLeadsByOrigin() {
        Object[] organicResult = {"organic", 5L};
        Object[] paidResult = {"paid", 3L};
        List<Object[]> countResults = List.of(organicResult, paidResult);

        when(leadQualifiedRepository.countLeadsByOrigin()).thenReturn(countResults);

        Map<String, Long> result = leadQualifiedService.countLeadsByOrigin();

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(2);
        assertThat(result.get("organic")).isEqualTo(5L);
        assertThat(result.get("paid")).isEqualTo(3L);
        verify(leadQualifiedRepository).countLeadsByOrigin();
    }

    @Test
    void shouldReturnLeadsByOriginAndDateRange() {
        String origin = "organic";
        LocalDateTime startDate = testDate.minusDays(1);
        LocalDateTime endDate = testDate.plusDays(1);
        List<LeadQualified> leads = List.of(leadQualified);

        when(leadQualifiedRepository.findByOriginAndDateRange(origin, startDate, endDate)).thenReturn(leads);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        List<LeadQualifiedResponseDto> result = leadQualifiedService.getByOriginAndDateRange(origin, startDate, endDate);

        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findByOriginAndDateRange(origin, startDate, endDate);
    }

    @Test
    void shouldCreateLeadQualifiedSuccessfully() {
        when(leadQualifiedMapper.toEntity(requestDto)).thenReturn(leadQualified);
        when(leadQualifiedRepository.save(leadQualified)).thenReturn(leadQualified);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        LeadQualifiedResponseDto result = leadQualifiedService.create(requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(leadQualifiedMapper).toEntity(requestDto);
        verify(leadQualifiedRepository).save(leadQualified);
    }

    @Test
    void shouldUpdateLeadQualifiedSuccessfully() {
        when(leadQualifiedRepository.findById(mqlId)).thenReturn(Optional.of(leadQualified));
        when(leadQualifiedRepository.save(leadQualified)).thenReturn(leadQualified);
        when(leadQualifiedMapper.toDto(leadQualified)).thenReturn(responseDto);

        LeadQualifiedResponseDto result = leadQualifiedService.update(mqlId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(responseDto);
        verify(leadQualifiedRepository).findById(mqlId);
        verify(leadQualifiedMapper).updateEntityFromDto(requestDto, leadQualified);
        verify(leadQualifiedRepository).save(leadQualified);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingNonExistentLeadQualified() {
        when(leadQualifiedRepository.findById(mqlId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> leadQualifiedService.update(mqlId, requestDto));
        verify(leadQualifiedRepository).findById(mqlId);
        verify(leadQualifiedMapper, never()).updateEntityFromDto(any(), any());
        verify(leadQualifiedRepository, never()).save(any());
    }

    @Test
    void shouldDeleteLeadQualifiedSuccessfully() {
        when(leadQualifiedRepository.findById(mqlId)).thenReturn(Optional.of(leadQualified));

        leadQualifiedService.delete(mqlId);

        verify(leadQualifiedRepository).findById(mqlId);
        verify(leadQualifiedRepository).delete(leadQualified);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDeletingNonExistentLeadQualified() {
        when(leadQualifiedRepository.findById(mqlId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> leadQualifiedService.delete(mqlId));
        verify(leadQualifiedRepository).findById(mqlId);
        verify(leadQualifiedRepository, never()).delete(any());
    }
}
