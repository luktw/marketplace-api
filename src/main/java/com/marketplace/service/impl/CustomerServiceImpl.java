package com.marketplace.service.impl;

import com.marketplace.dto.request.CustomerRequestDto;
import com.marketplace.dto.response.CustomerResponseDto;
import com.marketplace.entity.Customer;
import com.marketplace.mapper.CrudMapper;
import com.marketplace.mapper.CustomerMapper;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service implementation for Customer entity operations.
 * Extends AbstractCrudService to inherit standard CRUD operations with Template Method pattern.
 * All common CRUD logic is handled by the base class, eliminating code duplication.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerServiceImpl
        extends AbstractCrudService<Customer, UUID, CustomerRequestDto, CustomerResponseDto>
        implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    protected JpaRepository<Customer, UUID> getRepository() {
        return customerRepository;
    }

    @Override
    protected CrudMapper<Customer, CustomerRequestDto, CustomerResponseDto> getMapper() {
        return customerMapper;
    }

    @Override
    protected String getEntityName() {
        return "Customer";
    }

    // Additional customer-specific methods can be added here
}
