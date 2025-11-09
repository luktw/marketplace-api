package com.marketplace.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequestDto {
    
    @NotNull(message = "Order ID is required")
    private UUID orderId;
    
    @NotNull(message = "Order item ID is required")
    @Min(value = 1, message = "Order item ID must be a positive number")
    private Integer orderItemId;
    
    @NotNull(message = "Product ID is required")
    private UUID productId;
    
    @NotNull(message = "Seller ID is required")
    private UUID sellerId;
    
    @NotNull(message = "Shipping limit date is required")
    private LocalDateTime shippingLimitDate;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;
    
    @NotNull(message = "Freight value is required")
    @DecimalMin(value = "0.00", message = "Freight value must be non-negative")
    private BigDecimal freightValue;
} 