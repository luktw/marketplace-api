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

import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "sellers")
public class Seller {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "seller_id")
    private UUID sellerId;

    @Column(name = "seller_zip_code_prefix")
    private String sellerZipCodePrefix;

    @Column(name = "seller_city")
    private String sellerCity;

    @Column(name = "seller_state")
    private String sellerState;

    // One-to-many relationship with order items
    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;

    // One-to-many relationship with leads_closed
    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<LeadClosed> leadsClosed;
}
