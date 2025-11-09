package com.marketplace.controller;

import com.marketplace.dto.request.OrderRequestDto;
import com.marketplace.dto.response.OrderResponseDto;
import com.marketplace.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class OrderControllerUnitTest {

    private OrderService orderService;
    private OrderController controller;
    private UUID id;
    private OrderResponseDto dto;

    @BeforeEach
    void setup() {
        orderService = Mockito.mock(OrderService.class);
        controller = new OrderController(orderService);
        id = UUID.randomUUID();
        dto = new OrderResponseDto(
                id,
                UUID.randomUUID(),
                "CREATED",
                null,
                null,
                null,
                null,
                null
        );
    }

    @Test
    void list() {
        when(orderService.list(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(dto)));
        var response = controller.list(Pageable.unpaged());
        var body = response.getBody();
        if (body == null) {
            throw new AssertionError("Response body should not be null");
        }
        assertThat(body.getData().getContent()).hasSize(1);
    }

    @Test
    void getById() {
        when(orderService.getById(id)).thenReturn(dto);
        var response = controller.get(id);
        var body = response.getBody();
        if (body == null) {
            throw new AssertionError("Response body should not be null");
        }
        assertThat(body.getData()).isEqualTo(dto);
    }

    @Test
    void create() {
        OrderRequestDto req = new OrderRequestDto(UUID.randomUUID(), "CREATED", null);
        when(orderService.create(req)).thenReturn(dto);
        var response = controller.create(req);
        var body = response.getBody();
        if (body == null) {
            throw new AssertionError("Response body should not be null");
        }
        assertThat(body.getData()).isEqualTo(dto);
    }

    @Test
    void update() {
        OrderRequestDto req = new OrderRequestDto(UUID.randomUUID(), "SHIPPED", null);
        when(orderService.update(id, req)).thenReturn(dto);
        var response = controller.update(id, req);
        var body = response.getBody();
        if (body == null) {
            throw new AssertionError("Response body should not be null");
        }
        assertThat(body.getData()).isEqualTo(dto);
    }

    @Test
    void delete_ok() {
        controller.delete(id);
        Mockito.verify(orderService).delete(id);
    }
}
