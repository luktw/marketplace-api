package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "leads_qualified")
public class LeadQualified {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "mql_id")
    private UUID mqlId;

    @Column(name = "first_contact_date")
    private LocalDateTime firstContactDate;

    @Column(name = "landing_page_id")
    private String landingPageId;

    @Column(name = "origin")
    private String origin;

    // One-to-many relationship with leads_closed
    @OneToMany(mappedBy = "leadQualified", fetch = FetchType.LAZY)
    private List<LeadClosed> leadsClosed;
}
