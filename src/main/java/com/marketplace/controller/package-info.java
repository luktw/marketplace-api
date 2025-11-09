/**
 * REST Controller Layer for the Marketplace Application.
 * 
 * <p>This package contains all REST controllers that handle HTTP requests and responses.
 * Controllers are responsible for:</p>
 * <ul>
 *   <li>Request validation and parameter binding</li>
 *   <li>Delegating business logic to service layer</li>
 *   <li>Response formatting with consistent API structure</li>
 *   <li>HTTP status code management</li>
 *   <li>Exception handling coordination</li>
 * </ul>
 * 
 * <h2>API Design Principles</h2>
 * <ul>
 *   <li><strong>RESTful Design</strong> - Following REST conventions for resource naming</li>
 *   <li><strong>Consistent Response Format</strong> - Using {@link com.marketplace.dto.ApiResponse} wrapper</li>
 *   <li><strong>Validation</strong> - Jakarta Bean Validation on request DTOs</li>
 *   <li><strong>Pagination</strong> - Spring Data's Pageable for list endpoints</li>
 *   <li><strong>Security</strong> - Authorization handled by Spring Security</li>
 * </ul>
 * 
 * <h2>Available Controllers</h2>
 * <ul>
 *   <li>{@link com.marketplace.controller.CustomerController} - Customer management operations</li>
 *   <li>{@link com.marketplace.controller.ProductController} - Product catalog management</li>
 *   <li>{@link com.marketplace.controller.OrderController} - Order processing</li>
 * </ul>
 * 
 * @see com.marketplace.dto
 * @see com.marketplace.service
 */
package com.marketplace.controller; 