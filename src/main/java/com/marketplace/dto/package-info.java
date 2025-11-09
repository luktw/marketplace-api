/**
 * Data Transfer Objects (DTOs) for the Marketplace Application.
 * 
 * <p>This package contains DTOs that define the contract for API communication.
 * All DTOs are implemented as Java 21 records for immutability and conciseness.</p>
 * 
 * <h2>Design Principles</h2>
 * <ul>
 *   <li><strong>Java 21 Records</strong> - Using records for immutable data structures</li>
 *   <li><strong>Validation</strong> - Jakarta Bean Validation annotations for constraints</li>
 *   <li><strong>Compact Constructors</strong> - Additional validation in record constructors</li>
 *   <li><strong>Separation of Concerns</strong> - Request and Response DTOs when needed</li>
 *   <li><strong>API Versioning</strong> - Consistent structure for API evolution</li>
 * </ul>
 * 
 * <h2>DTO Categories</h2>
 * <ul>
 *   <li><strong>Request DTOs</strong> - For API input validation and binding</li>
 *   <li><strong>Response DTOs</strong> - For API output serialization</li>
 *   <li><strong>API Response Wrapper</strong> - {@link com.marketplace.dto.ApiResponse} for consistent response format</li>
 * </ul>
 * 
 * <h2>Validation Strategy</h2>
 * <ul>
 *   <li><strong>Bean Validation</strong> - Standard annotations like {@code @NotNull}, {@code @Valid}</li>
 *   <li><strong>Custom Constraints</strong> - Pattern validation for business rules</li>
 *   <li><strong>Constructor Validation</strong> - Additional checks in record compact constructors</li>
 * </ul>
 * 
 * @see com.marketplace.controller
 * @see com.marketplace.mapper
 */
package com.marketplace.dto; 