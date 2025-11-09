package com.marketplace.mapper;

import com.marketplace.dto.request.ProductRequestDto;
import com.marketplace.dto.response.ProductResponseDto;
import com.marketplace.entity.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductMapper extends CrudMapper<Product, ProductRequestDto, ProductResponseDto> {

    @Override
    ProductResponseDto toDto(Product entity);

    @Override
    @Mapping(target = "productId", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "categoryTranslation", ignore = true)
    Product toEntity(ProductRequestDto dto);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "productId", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "categoryTranslation", ignore = true)
    void updateEntityFromDto(ProductRequestDto dto, @MappingTarget Product entity);
}
