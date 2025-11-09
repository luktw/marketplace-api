package com.marketplace.service;

import com.marketplace.dto.request.CustomerRequestDto;
import com.marketplace.dto.response.CustomerResponseDto;
import com.marketplace.entity.Customer;
import com.marketplace.exception.ExceptionFactory;
import com.marketplace.exception.NotFoundException;
import com.marketplace.mapper.CustomerMapper;
import com.marketplace.repository.CustomerRepository;
import com.marketplace.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @Mock
    private ExceptionFactory exceptionFactory;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private UUID customerId;
    private Customer entity;
    private CustomerResponseDto responseDto;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        entity = Customer.builder()
                .customerId(customerId)
                .customerUniqueId("U123")
                .customerZipCodePrefix("01310")
                .customerCity("São Paulo")
                .customerState("SP")
                .build();
        responseDto = new CustomerResponseDto(
                customerId,
                "U123",
                "01310",
                "São Paulo",
                "SP"
        );
        // Inject the mocked ExceptionFactory into the parent class field
        ReflectionTestUtils.setField(customerService, "exceptionFactory", exceptionFactory);
    }

    @Test
    void shouldReturnPageOfCustomersWhenListing() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(customerRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(customerMapper.toDto(entity)).thenReturn(responseDto);

        Page<CustomerResponseDto> page = customerService.list(pageable);

        assertThat(page.getContent()).containsExactly(responseDto);
        verify(customerRepository).findAll(pageable);
    }

    @Test
    void shouldReturnCustomerWhenFoundById() {
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(entity));
        when(customerMapper.toDto(entity)).thenReturn(responseDto);

        CustomerResponseDto dto = customerService.getById(customerId);

        assertThat(dto).isEqualTo(responseDto);
        verify(customerRepository).findById(customerId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenCustomerNotFoundById() {
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
        when(exceptionFactory.notFound(anyString(), any()))
                .thenReturn(new NotFoundException("Customer not found with ID: " + customerId.toString().substring(0, 8)));

        assertThatThrownBy(() -> customerService.getById(customerId))
                .isInstanceOf(NotFoundException.class);
        verify(customerRepository).findById(customerId);
    }

    @Test
    void shouldCreateCustomerSuccessfully() {
        CustomerRequestDto req = new CustomerRequestDto(
            "U123",
            "01310",
            "São Paulo",
            "SP"
        );
        Customer entity = Customer.builder()
                .customerUniqueId("U123")
                .customerZipCodePrefix("01310")
                .customerCity("São Paulo")
                .customerState("SP")
                .build();
        Customer saved = Customer.builder()
                .customerId(UUID.randomUUID())
                .customerUniqueId("U123")
                .customerZipCodePrefix("01310")
                .customerCity("São Paulo")
                .customerState("SP")
                .build();
        CustomerResponseDto expectedDto = new CustomerResponseDto(
                saved.getCustomerId(),
                "U123",
                "01310",
                "São Paulo",
                "SP"
        );

        when(customerMapper.toEntity(req)).thenReturn(entity);
        when(customerRepository.save(entity)).thenReturn(saved);
        when(customerMapper.toDto(saved)).thenReturn(expectedDto);

        CustomerResponseDto result = customerService.create(req);

        assertThat(result).isEqualTo(expectedDto);
        verify(customerMapper).toEntity(req);
        verify(customerRepository).save(entity);
        verify(customerMapper).toDto(saved);
    }

    @Test
    void shouldUpdateCustomerSuccessfully() {
        CustomerRequestDto req = new CustomerRequestDto(
            "U456",
            "20040",
            "Rio de Janeiro",
            "RJ"
        );
        Customer existing = Customer.builder()
                .customerId(customerId)
                .customerUniqueId("U123")
                .customerZipCodePrefix("01310")
                .customerCity("São Paulo")
                .customerState("SP")
                .build();
        Customer saved = Customer.builder()
                .customerId(customerId)
                .customerUniqueId("U456")
                .customerZipCodePrefix("20040")
                .customerCity("Rio de Janeiro")
                .customerState("RJ")
                .build();
        CustomerResponseDto expectedDto = new CustomerResponseDto(
                customerId,
                "U456",
                "20040",
                "Rio de Janeiro",
                "RJ"
        );

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(existing));
        doAnswer(invocation -> {
            CustomerRequestDto source = invocation.getArgument(0);
            Customer target = invocation.getArgument(1);
            if (source.customerCity() != null) {
                target.setCustomerCity(source.customerCity());
            }
            if (source.customerUniqueId() != null) {
                target.setCustomerUniqueId(source.customerUniqueId());
            }
            if (source.customerZipCodePrefix() != null) {
                target.setCustomerZipCodePrefix(source.customerZipCodePrefix());
            }
            if (source.customerState() != null) {
                target.setCustomerState(source.customerState());
            }
            return null;
        }).when(customerMapper).updateEntityFromDto(eq(req), eq(existing));
        when(customerRepository.save(existing)).thenReturn(saved);
        when(customerMapper.toDto(saved)).thenReturn(expectedDto);

        CustomerResponseDto result = customerService.update(customerId, req);

        assertThat(result).isEqualTo(expectedDto);
        verify(customerRepository).findById(customerId);
        verify(customerMapper).updateEntityFromDto(req, existing);
        verify(customerRepository).save(existing);
        verify(customerMapper).toDto(saved);
    }

    @Test
    void shouldDeleteCustomerSuccessfully() {
        when(customerRepository.existsById(customerId)).thenReturn(true);

        customerService.delete(customerId);

        verify(customerRepository).existsById(customerId);
        verify(customerRepository).deleteById(customerId);
    }
}
