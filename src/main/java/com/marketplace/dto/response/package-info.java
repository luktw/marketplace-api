/**
 * Response Data Transfer Objects for the Marketplace Application.
 * 
 * <p>This package contains all Response DTOs that define the output contracts
 * for API endpoints. All response DTOs are implemented as Java 21 records
 * for immutability and consistent serialization.</p>
 * 
 * <h2>Design Principles</h2>
 * <ul>
 *   <li><strong>Java 21 Records</strong> - Immutable data structures for consistent responses</li>
 *   <li><strong>Data Consistency</strong> - Standardized field naming and formatting</li>
 *   <li><strong>JSON-Friendly</strong> - Compatible with Jackson serialization</li>
 *   <li><strong>Version-Safe</strong> - Designed for API evolution without breaking changes</li>
 * </ul>
 * 
 * <h2>Response Format</h2>
 * <ul>
 *   <li><strong>Null Safety</strong> - Optional fields clearly defined</li>
 *   <li><strong>Type Safety</strong> - Strong typing for all response fields</li>
 *   <li><strong>Consistent Naming</strong> - camelCase field names following Java conventions</li>
 *   <li><strong>Pagination Support</strong> - Compatible with Spring Data Page responses</li>
 * </ul>
 * 
 * <h2>Available Response DTOs</h2>
 * <ul>
 *   <li>{@link com.marketplace.dto.response.CustomerResponseDto} - Customer information</li>
 *   <li>{@link com.marketplace.dto.response.ProductResponseDto} - Product details</li>
 *   <li>{@link com.marketplace.dto.response.OrderResponseDto} - Order information</li>
 *   <li>{@link com.marketplace.dto.response.OrderItemResponseDto} - Order item details</li>
 *   <li>{@link com.marketplace.dto.response.OrderPaymentResponseDto} - Payment information</li>
 * </ul>
 * 
 * @see com.marketplace.dto.request  
 * @see com.marketplace.dto.ApiResponse
 * @see com.marketplace.mapper
 */
package com.marketplace.dto.response; 