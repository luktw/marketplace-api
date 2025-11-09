package com.marketplace.mapper;

import com.marketplace.dto.request.OrderRequestDto;
import com.marketplace.dto.response.OrderResponseDto;
import com.marketplace.entity.Order;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "customerId", expression = "java(entity.getCustomer() != null ? entity.getCustomer().getCustomerId() : null)")
    OrderResponseDto toDto(Order entity);

    @Mapping(target = "orderId", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "payments", ignore = true)
    @Mapping(target = "review", ignore = true)
    @Mapping(target = "orderPurchaseTimestamp", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "orderApprovedAt", ignore = true)
    @Mapping(target = "orderDeliveredCarrierDate", ignore = true)
    @Mapping(target = "orderDeliveredCustomerDate", ignore = true)
    @Mapping(target = "customer", ignore = true)
    Order toEntity(OrderRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "orderId", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "payments", ignore = true)
    @Mapping(target = "review", ignore = true)
    @Mapping(target = "orderPurchaseTimestamp", ignore = true)
    @Mapping(target = "orderApprovedAt", ignore = true)
    @Mapping(target = "orderDeliveredCarrierDate", ignore = true)
    @Mapping(target = "orderDeliveredCustomerDate", ignore = true)
    @Mapping(target = "customer", ignore = true)
    void updateEntityFromDto(OrderRequestDto dto, @MappingTarget Order entity);
}
