package com.marketplace.repository;

import com.marketplace.entity.LeadQualified;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeadQualifiedRepository extends JpaRepository<LeadQualified, UUID> {
    
    // Find leads by landing page ID
    List<LeadQualified> findByLandingPageId(String landingPageId);
    
    // Find leads by origin
    List<LeadQualified> findByOrigin(String origin);
    
    // Find leads created after a specific date
    List<LeadQualified> findByFirstContactDateAfter(LocalDateTime date);
    
    // Find leads created between two dates
    List<LeadQualified> findByFirstContactDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Custom query to find leads with closed deals
    @Query("SELECT lq FROM LeadQualified lq WHERE EXISTS (SELECT lc FROM LeadClosed lc WHERE lc.mqlId = lq.mqlId)")
    List<LeadQualified> findLeadsWithClosedDeals();
    
    // Custom query to find leads without closed deals
    @Query("SELECT lq FROM LeadQualified lq WHERE NOT EXISTS (SELECT lc FROM LeadClosed lc WHERE lc.mqlId = lq.mqlId)")
    List<LeadQualified> findLeadsWithoutClosedDeals();
    
    // Count leads by origin
    @Query("SELECT lq.origin, COUNT(lq) FROM LeadQualified lq GROUP BY lq.origin")
    List<Object[]> countLeadsByOrigin();
    
    // Find leads by origin and date range
    @Query("SELECT lq FROM LeadQualified lq WHERE lq.origin = :origin AND lq.firstContactDate BETWEEN :startDate AND :endDate")
    List<LeadQualified> findByOriginAndDateRange(
            @Param("origin") String origin,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
} 