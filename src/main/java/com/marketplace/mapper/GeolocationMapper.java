package com.marketplace.mapper;

import com.marketplace.dto.request.GeolocationRequestDto;
import com.marketplace.dto.response.GeolocationResponseDto;
import com.marketplace.entity.Geolocation;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface GeolocationMapper {

    @Mapping(target = "distanceKm", ignore = true)
    GeolocationResponseDto toDto(Geolocation entity);

    Geolocation toEntity(GeolocationRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(GeolocationRequestDto dto, @MappingTarget Geolocation entity);
} 