package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "leads_closed")
public class LeadClosed {
    @Id
    @Column(name = "mql_id")
    private UUID mqlId;

    @Column(name = "seller_id")
    private UUID sellerId;

    @Column(name = "sdr_id")
    private String sdrId;

    @Column(name = "sr_id")
    private String srId;

    @Column(name = "won_date")
    private LocalDateTime wonDate;

    @Column(name = "business_segment")
    private String businessSegment;

    @Column(name = "lead_type")
    private String leadType;

    @Column(name = "lead_behaviour_profile")
    private String leadBehaviourProfile;

    @Column(name = "has_company")
    private Boolean hasCompany;

    @Column(name = "has_gtin")
    private Boolean hasGtin;

    @Column(name = "average_stock")
    private Integer averageStock;

    @Column(name = "business_type")
    private String businessType;

    @Column(name = "declared_product_catalog_size")
    private Integer declaredProductCatalogSize;

    @Column(name = "declared_monthly_revenue", precision = 10, scale = 2)
    private BigDecimal declaredMonthlyRevenue;

    // Foreign key relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mql_id", referencedColumnName = "mql_id", insertable = false, updatable = false)
    private LeadQualified leadQualified;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", referencedColumnName = "seller_id", insertable = false, updatable = false)
    private Seller seller;
}
