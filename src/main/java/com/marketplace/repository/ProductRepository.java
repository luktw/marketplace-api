package com.marketplace.repository;

import com.marketplace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    
    List<Product> findByProductCategoryName(String productCategoryName);
    
    List<Product> findByProductWeightGBetween(Integer minWeight, Integer maxWeight);
    
    List<Product> findByProductLengthCmBetween(Integer minLength, Integer maxLength);
    
    List<Product> findByProductPhotosQtyGreaterThan(Integer minPhotos);
    
    @Query("SELECT p FROM Product p WHERE p.productCategoryName = :categoryName")
    List<Product> findByCategory(@Param("categoryName") String categoryName);
    
    @Query("SELECT DISTINCT p.productCategoryName FROM Product p WHERE p.productCategoryName IS NOT NULL")
    List<String> findAllCategories();
    
    @Query("SELECT p FROM Product p WHERE p.productWeightG BETWEEN :minWeight AND :maxWeight")
    List<Product> findByWeightRange(@Param("minWeight") Integer minWeight, @Param("maxWeight") Integer maxWeight);
    
    @Query("SELECT p FROM Product p WHERE p.productLengthCm * p.productWidthCm * p.productHeightCm BETWEEN :minVolume AND :maxVolume")
    List<Product> findByVolumeRange(@Param("minVolume") Integer minVolume, @Param("maxVolume") Integer maxVolume);
    
    // Find products with complete dimension data
    @Query("SELECT p FROM Product p WHERE p.productLengthCm IS NOT NULL AND p.productWidthCm IS NOT NULL AND p.productHeightCm IS NOT NULL")
    List<Product> findProductsWithCompleteDimensions();
}
