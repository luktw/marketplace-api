/**
 * Request Data Transfer Objects for the Marketplace Application.
 * 
 * <p>This package contains all Request DTOs that define the input contracts
 * for API endpoints. All request DTOs are implemented as Java 21 records
 * with comprehensive validation.</p>
 * 
 * <h2>Design Principles</h2>
 * <ul>
 *   <li><strong>Java 21 Records</strong> - Immutable data structures with compact constructors</li>
 *   <li><strong>Validation-First</strong> - Jakarta Bean Validation with custom business rules</li>
 *   <li><strong>Fail-Fast</strong> - Input validation in compact constructors</li>
 *   <li><strong>Domain-Driven</strong> - DTOs align with business domain concepts</li>
 * </ul>
 * 
 * <h2>Validation Strategy</h2>
 * <ul>
 *   <li><strong>Standard Constraints</strong> - {@code @NotNull}, {@code @NotBlank}, {@code @Pattern}</li>
 *   <li><strong>Custom Validation</strong> - Business rule validation in compact constructors</li>
 *   <li><strong>Null Safety</strong> - Explicit null checks with meaningful error messages</li>
 *   <li><strong>Format Validation</strong> - Regex patterns for structured data (ZIP codes, etc.)</li>
 * </ul>
 * 
 * <h2>Available Request DTOs</h2>
 * <ul>
 *   <li>{@link com.marketplace.dto.request.CustomerRequestDto} - Customer creation/update</li>
 *   <li>{@link com.marketplace.dto.request.ProductRequestDto} - Product catalog management</li>
 *   <li>{@link com.marketplace.dto.request.OrderRequestDto} - Order processing</li>
 *   <li>{@link com.marketplace.dto.request.OrderItemRequestDto} - Order item details</li>
 *   <li>{@link com.marketplace.dto.request.OrderPaymentRequestDto} - Payment information</li>
 * </ul>
 * 
 * @see com.marketplace.dto.response
 * @see com.marketplace.controller
 * @see jakarta.validation.constraints
 */
package com.marketplace.dto.request; 