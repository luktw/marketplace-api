package com.marketplace.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPaymentRequestDto {
    
    @NotNull(message = "Order ID is required")
    private UUID orderId;
    
    @NotNull(message = "Payment sequential is required")
    @Min(value = 1, message = "Payment sequential must be a positive number")
    private Integer paymentSequential;
    
    @NotBlank(message = "Payment type is required")
    private String paymentType;
    
    @NotNull(message = "Payment installments is required")
    @Min(value = 1, message = "Payment installments must be a positive number")
    private Integer paymentInstallments;
    
    @NotNull(message = "Payment value is required")
    @DecimalMin(value = "0.01", message = "Payment value must be greater than zero")
    private BigDecimal paymentValue;
} 