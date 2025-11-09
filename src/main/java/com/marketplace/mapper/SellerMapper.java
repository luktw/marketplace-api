package com.marketplace.mapper;

import com.marketplace.dto.request.SellerRequestDto;
import com.marketplace.dto.response.SellerResponseDto;
import com.marketplace.entity.Seller;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface SellerMapper {

    @Mapping(target = "orderCount", ignore = true)
    SellerResponseDto toDto(Seller entity);

    @Mapping(target = "sellerId", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "leadsClosed", ignore = true)
    Seller toEntity(SellerRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "sellerId", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "leadsClosed", ignore = true)
    void updateEntityFromDto(SellerRequestDto dto, @MappingTarget Seller entity);
} 