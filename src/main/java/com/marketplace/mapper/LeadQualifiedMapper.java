package com.marketplace.mapper;

import com.marketplace.dto.request.LeadQualifiedRequestDto;
import com.marketplace.dto.response.LeadQualifiedResponseDto;
import com.marketplace.entity.LeadQualified;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface LeadQualifiedMapper {

    @Mapping(target = "closedDealsCount", ignore = true)
    LeadQualifiedResponseDto toDto(LeadQualified entity);

    @Mapping(target = "mqlId", ignore = true)
    @Mapping(target = "leadsClosed", ignore = true)
    LeadQualified toEntity(LeadQualifiedRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "mqlId", ignore = true)
    @Mapping(target = "leadsClosed", ignore = true)
    void updateEntityFromDto(LeadQualifiedRequestDto dto, @MappingTarget LeadQualified entity);
} 