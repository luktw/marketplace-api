package com.marketplace.mapper;

import com.marketplace.dto.request.ProductCategoryTranslationRequestDto;
import com.marketplace.dto.response.ProductCategoryTranslationResponseDto;
import com.marketplace.entity.ProductCategoryTranslation;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductCategoryTranslationMapper {

    @Mapping(target = "productCount", ignore = true)
    ProductCategoryTranslationResponseDto toDto(ProductCategoryTranslation entity);

    @Mapping(target = "products", ignore = true)
    ProductCategoryTranslation toEntity(ProductCategoryTranslationRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "products", ignore = true)
    void updateEntityFromDto(ProductCategoryTranslationRequestDto dto, @MappingTarget ProductCategoryTranslation entity);
} 