package com.marketplace.repository;

import com.marketplace.entity.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SellerRepository extends JpaRepository<Seller, UUID> {
    
    List<Seller> findBySellerState(String sellerState);
    
    List<Seller> findBySellerCity(String sellerCity);
    
    List<Seller> findBySellerZipCodePrefix(String sellerZipCodePrefix);
    
    @Query("SELECT s FROM Seller s WHERE s.sellerState = :state AND s.sellerCity = :city")
    List<Seller> findByStateAndCity(@Param("state") String state, @Param("city") String city);
    
    @Query("SELECT s FROM Seller s WHERE s.sellerZipCodePrefix = :zipCode")
    List<Seller> findByZipCode(@Param("zipCode") String zipCode);
    
    // Find sellers with order items
    @Query("SELECT DISTINCT s FROM Seller s WHERE EXISTS (SELECT oi FROM OrderItem oi WHERE oi.sellerId = s.sellerId)")
    List<Seller> findSellersWithOrders();
    
    // Count sellers by state
    @Query("SELECT COUNT(s) FROM Seller s WHERE s.sellerState = :state")
    Long countByState(@Param("state") String state);
}
