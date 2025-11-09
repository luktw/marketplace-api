package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "product_category_name_translation")
public class ProductCategoryTranslation {
    @Id
    @Column(name = "product_category_name")
    private String productCategoryName;

    @Column(name = "product_category_name_english")
    private String productCategoryNameEnglish;

    // One-to-many relationship with products that reference this category
    @OneToMany(mappedBy = "categoryTranslation", fetch = FetchType.LAZY)
    private List<Product> products;
}
