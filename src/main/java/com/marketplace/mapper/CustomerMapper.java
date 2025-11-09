package com.marketplace.mapper;

import com.marketplace.dto.request.CustomerRequestDto;
import com.marketplace.dto.response.CustomerResponseDto;
import com.marketplace.entity.Customer;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CustomerMapper extends CrudMapper<Customer, CustomerRequestDto, CustomerResponseDto> {

    @Override
    CustomerResponseDto toDto(Customer entity);

    @Override
    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "orders", ignore = true)
    Customer toEntity(CustomerRequestDto dto);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "orders", ignore = true)
    void updateEntityFromDto(CustomerRequestDto dto, @MappingTarget Customer entity);
}
