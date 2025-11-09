package com.marketplace.mapper;

import com.marketplace.dto.request.OrderReviewRequestDto;
import com.marketplace.dto.response.OrderReviewResponseDto;
import com.marketplace.entity.OrderReview;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface OrderReviewMapper {

    @Mapping(target = "orderStatus", ignore = true)
    OrderReviewResponseDto toDto(OrderReview entity);

    @Mapping(target = "reviewId", ignore = true)
    @Mapping(target = "order", ignore = true)
    OrderReview toEntity(OrderReviewRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "reviewId", ignore = true)
    @Mapping(target = "order", ignore = true)
    void updateEntityFromDto(OrderReviewRequestDto dto, @MappingTarget OrderReview entity);
} 