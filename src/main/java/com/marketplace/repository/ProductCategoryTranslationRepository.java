package com.marketplace.repository;

import com.marketplace.entity.ProductCategoryTranslation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductCategoryTranslationRepository extends JpaRepository<ProductCategoryTranslation, String> {
    
    // Find category translation by category name
    Optional<ProductCategoryTranslation> findByProductCategoryName(String productCategoryName);
    
    // Find all category names that have English translations
    @Query("SELECT pct FROM ProductCategoryTranslation pct WHERE pct.productCategoryNameEnglish IS NOT NULL")
    List<ProductCategoryTranslation> findCategoriesWithEnglishTranslations();
    
    // Get all distinct category names
    @Query("SELECT DISTINCT pct.productCategoryName FROM ProductCategoryTranslation pct")
    List<String> findAllCategoryNames();
    
    // Find categories by English name
    List<ProductCategoryTranslation> findByProductCategoryNameEnglish(String englishName);
    
    // Check if a category exists
    @Query("SELECT COUNT(pct) > 0 FROM ProductCategoryTranslation pct WHERE pct.productCategoryName = :categoryName")
    boolean existsByProductCategoryName(@Param("categoryName") String categoryName);
}
