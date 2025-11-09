package com.marketplace.mapper;

import com.marketplace.dto.request.OrderPaymentRequestDto;
import com.marketplace.dto.response.OrderPaymentResponseDto;
import com.marketplace.entity.OrderPayment;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface OrderPaymentMapper {

    @Mapping(target = "orderStatus", ignore = true)
    OrderPaymentResponseDto toDto(OrderPayment entity);

    @Mapping(target = "order", ignore = true)
    OrderPayment toEntity(OrderPaymentRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "order", ignore = true)
    void updateEntityFromDto(OrderPaymentRequestDto dto, @MappingTarget OrderPayment entity);
} 