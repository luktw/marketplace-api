package com.marketplace.mapper;

import com.marketplace.dto.request.LeadClosedRequestDto;
import com.marketplace.dto.response.LeadClosedResponseDto;
import com.marketplace.entity.LeadClosed;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface LeadClosedMapper {

    @Mapping(target = "sellerCity", ignore = true)
    @Mapping(target = "sellerState", ignore = true)
    LeadClosedResponseDto toDto(LeadClosed entity);

    @Mapping(target = "leadQualified", ignore = true)
    @Mapping(target = "seller", ignore = true)
    LeadClosed toEntity(LeadClosedRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "leadQualified", ignore = true)
    @Mapping(target = "seller", ignore = true)
    void updateEntityFromDto(LeadClosedRequestDto dto, @MappingTarget LeadClosed entity);
} 