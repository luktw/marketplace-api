package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "customer_id")
    private UUID customerId;

    @NotBlank(message = "Customer unique ID is required")
    @Size(max = 255, message = "Customer unique ID must not exceed 255 characters")
    @Column(name = "customer_unique_id")
    private String customerUniqueId;

    @NotBlank(message = "ZIP code prefix is required")
    @Pattern(regexp = "\\d{5}", message = "ZIP code prefix must be 5 digits")
    @Column(name = "customer_zip_code_prefix")
    private String customerZipCodePrefix;

    @NotBlank(message = "Customer city is required")
    @Size(max = 255, message = "Customer city must not exceed 255 characters")
    @Column(name = "customer_city")
    private String customerCity;

    @NotBlank(message = "Customer state is required")
    @Size(max = 50, message = "Customer state must not exceed 50 characters")
    @Column(name = "customer_state")
    private String customerState;

    // One-to-many relationship with orders
    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Order> orders;
}
