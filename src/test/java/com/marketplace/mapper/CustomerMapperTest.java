package com.marketplace.mapper;

import com.marketplace.dto.request.CustomerRequestDto;
import com.marketplace.entity.Customer;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.UUID;

class CustomerMapperTest {

    private final CustomerMapper mapper = Mappers.getMapper(CustomerMapper.class);

    @Test
    void toEntity() {
        CustomerRequestDto req = new CustomerRequestDto(
            "U123",
            "12345",
            "Jakarta", 
            "JK"
        );
        Customer entity = mapper.toEntity(req);
        assertThat(entity.getCustomerUniqueId()).isEqualTo("U123");
        assertThat(entity.getCustomerZipCodePrefix()).isEqualTo("12345");
        assertThat(entity.getCustomerCity()).isEqualTo("Jakarta");
        assertThat(entity.getCustomerState()).isEqualTo("JK");
    }

    @Test
    void updateEntityFromDto() {
        CustomerRequestDto patch = new CustomerRequestDto(
            "U456",
            "67890", 
            "Bandung",
            "JB"
        );
        Customer existing = Customer.builder()
                .customerId(UUID.randomUUID())
                .customerUniqueId("U123")
                .customerZipCodePrefix("12345")
                .customerCity("Jakarta")
                .customerState("JK")
                .build();

        mapper.updateEntityFromDto(patch, existing);

        assertThat(existing.getCustomerUniqueId()).isEqualTo("U456");
        assertThat(existing.getCustomerZipCodePrefix()).isEqualTo("67890");
        assertThat(existing.getCustomerCity()).isEqualTo("Bandung");
        assertThat(existing.getCustomerState()).isEqualTo("JB");
    }
}
