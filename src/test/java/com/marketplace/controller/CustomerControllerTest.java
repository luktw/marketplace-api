package com.marketplace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.dto.request.CustomerRequestDto;
import com.marketplace.dto.response.CustomerResponseDto;
import com.marketplace.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    private UUID id;
    private CustomerResponseDto responseDto;

    CustomerControllerTest(
            @Autowired MockMvc mockMvc,
            @Autowired ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @BeforeEach
    void setup() {
        id = UUID.randomUUID();
        responseDto = new CustomerResponseDto(
                id,
                "U123",
                "12345",
                "Jakarta",
                "JK"
        );
    }

    @Test
    void listCustomers() throws Exception {
        when(customerService.list(any()))
                .thenReturn(new PageImpl<>(List.of(responseDto)));

        mockMvc.perform(get("/api/v1/customers"))
                .andExpect(status().isOk());
    }

    @Test
    void getCustomer() throws Exception {
        when(customerService.getById(id)).thenReturn(responseDto);

        mockMvc.perform(get("/api/v1/customers/{id}", id))
                .andExpect(status().isOk());
    }

    @Test
    void create() throws Exception {
        CustomerRequestDto req = new CustomerRequestDto(
            "U123",
            "12345",
            "Jakarta", 
            "JK"
        );
        when(customerService.create(any(CustomerRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    void update() throws Exception {
        CustomerRequestDto updateReq = new CustomerRequestDto(
            "U456",
            "67890",
            "Bandung",
            "JB"
        );
        when(customerService.update(eq(id), any(CustomerRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(put("/api/v1/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteCustomer() throws Exception {
        mockMvc.perform(delete("/api/v1/customers/{id}", id))
                .andExpect(status().isOk());
    }
}
