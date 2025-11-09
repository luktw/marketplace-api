package com.marketplace.repository;

import com.marketplace.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    
    // Find customer by unique ID
    Optional<Customer> findByCustomerUniqueId(String customerUniqueId);
    
    // Find customers by city
    List<Customer> findByCustomerCity(String city);
    
    // Find customers by state
    List<Customer> findByCustomerState(String state);
    
    // Find customers by zip code prefix
    List<Customer> findByCustomerZipCodePrefix(String zipCodePrefix);
    
    // Custom query to find customers with orders - fixed to use proper relationship navigation
    @Query("SELECT c FROM Customer c WHERE EXISTS (SELECT o FROM Order o WHERE o.customer = c)")
    List<Customer> findCustomersWithOrders();
}
