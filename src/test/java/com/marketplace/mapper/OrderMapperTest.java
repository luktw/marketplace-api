package com.marketplace.mapper;

import com.marketplace.dto.request.OrderRequestDto;
import com.marketplace.entity.Customer;
import com.marketplace.entity.Order;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderMapperTest {

    private final OrderMapper mapper = Mappers.getMapper(OrderMapper.class);

    @Test
    void toEntity() {
        OrderRequestDto req = new OrderRequestDto(
            UUID.randomUUID(),
            "PENDING",
            LocalDateTime.now().plusDays(7)
        );
        Order entity = mapper.toEntity(req);
        // Customer is now handled at service layer, so it should be null from mapper
        assertThat(entity.getCustomer()).isNull();
        assertThat(entity.getOrderStatus()).isEqualTo("PENDING");
        assertThat(entity.getOrderEstimatedDeliveryDate()).isEqualTo(req.orderEstimatedDeliveryDate());
    }

    @Test
    void updateEntityFromDto() {
        OrderRequestDto patch = new OrderRequestDto(null, "SHIPPED", null);
        Customer customer = Customer.builder()
                .customerId(UUID.randomUUID())
                .customerUniqueId(UUID.randomUUID().toString())
                .build();
        Order existing = Order.builder()
                .orderId(UUID.randomUUID())
                .customer(customer)
                .orderStatus("PENDING")
                .build();

        mapper.updateEntityFromDto(patch, existing);

        assertThat(existing.getOrderStatus()).isEqualTo("SHIPPED");
    }
}
