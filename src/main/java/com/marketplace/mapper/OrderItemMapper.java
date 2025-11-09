package com.marketplace.mapper;

import com.marketplace.dto.request.OrderItemRequestDto;
import com.marketplace.dto.response.OrderItemResponseDto;
import com.marketplace.entity.OrderItem;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(target = "productName", ignore = true)
    @Mapping(target = "sellerName", ignore = true)
    OrderItemResponseDto toDto(OrderItem entity);

    @Mapping(target = "order", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "seller", ignore = true)
    OrderItem toEntity(OrderItemRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "seller", ignore = true)
    void updateEntityFromDto(OrderItemRequestDto dto, @MappingTarget OrderItem entity);
} 