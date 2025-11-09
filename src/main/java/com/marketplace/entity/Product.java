package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "product_category_name")
    private String productCategoryName;

    @Column(name = "product_name_length")
    private Integer productNameLength;

    @Column(name = "product_description_length")
    private Integer productDescriptionLength;

    @Column(name = "product_photos_qty")
    private Integer productPhotosQty;

    @Column(name = "product_weight_g")
    private Integer productWeightG;

    @Column(name = "product_length_cm")
    private Integer productLengthCm;

    @Column(name = "product_height_cm")
    private Integer productHeightCm;

    @Column(name = "product_width_cm")
    private Integer productWidthCm;

    // Foreign key relationship to product category translation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_category_name", referencedColumnName = "product_category_name", insertable = false, updatable = false)
    private ProductCategoryTranslation categoryTranslation;

    // One-to-many relationship with order items
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;
}
