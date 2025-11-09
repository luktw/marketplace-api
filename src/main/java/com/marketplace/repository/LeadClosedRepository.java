package com.marketplace.repository;

import com.marketplace.entity.LeadClosed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeadClosedRepository extends JpaRepository<LeadClosed, UUID> {
    
    // Find closed leads by seller ID
    List<LeadClosed> findBySellerId(UUID sellerId);
    
    // Find closed leads by SDR ID
    List<LeadClosed> findBySdrId(String sdrId);
    
    // Find closed leads by SR ID
    List<LeadClosed> findBySrId(String srId);
    
    // Find closed leads by business segment
    List<LeadClosed> findByBusinessSegment(String businessSegment);
    
    // Find closed leads by lead type
    List<LeadClosed> findByLeadType(String leadType);
    
    // Find closed leads by won date after a specific date
    List<LeadClosed> findByWonDateAfter(LocalDateTime date);
    
    // Find closed leads by won date between two dates
    List<LeadClosed> findByWonDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Find closed leads with company
    List<LeadClosed> findByHasCompanyTrue();
    
    // Find closed leads with GTIN
    List<LeadClosed> findByHasGtinTrue();
    
    // Find closed leads with declared monthly revenue greater than a specified amount
    List<LeadClosed> findByDeclaredMonthlyRevenueGreaterThan(BigDecimal revenue);
    
    // Custom query to calculate total declared monthly revenue by business segment
    @Query("SELECT lc.businessSegment, SUM(lc.declaredMonthlyRevenue) FROM LeadClosed lc GROUP BY lc.businessSegment")
    List<Object[]> calculateTotalRevenueByBusinessSegment();
    
    // Custom query to count leads by business type
    @Query("SELECT lc.businessType, COUNT(lc) FROM LeadClosed lc GROUP BY lc.businessType")
    List<Object[]> countLeadsByBusinessType();
    
    // Custom query to find leads closed by a specific seller within a date range
    @Query("SELECT lc FROM LeadClosed lc WHERE lc.sellerId = :sellerId AND lc.wonDate BETWEEN :startDate AND :endDate")
    List<LeadClosed> findBySellerIdAndWonDateBetween(
            @Param("sellerId") UUID sellerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
} 