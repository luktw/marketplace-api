/**
 * Service Layer for Business Logic in the Marketplace Application.
 * 
 * <p>This package contains service interfaces and their implementations that handle
 * the core business logic of the application. The service layer acts as an intermediary
 * between the controller and repository layers.</p>
 * 
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li><strong>Business Logic</strong> - Core application rules and workflows</li>
 *   <li><strong>Transaction Management</strong> - Using {@code @Transactional} annotations</li>
 *   <li><strong>Data Transformation</strong> - Converting between DTOs and entities</li>
 *   <li><strong>Validation</strong> - Business rule validation beyond basic constraints</li>
 *   <li><strong>Exception Handling</strong> - Converting persistence exceptions to business exceptions</li>
 * </ul>
 * 
 * <h2>Design Patterns</h2>
 * <ul>
 *   <li><strong>Interface Segregation</strong> - Separate interfaces for each service</li>
 *   <li><strong>Implementation Pattern</strong> - Concrete implementations in {@code impl} subpackage</li>
 *   <li><strong>Dependency Injection</strong> - Constructor injection with Lombok {@code @RequiredArgsConstructor}</li>
 *   <li><strong>MapStruct Integration</strong> - Automated DTO-Entity mapping</li>
 * </ul>
 * 
 * <h2>Transaction Strategy</h2>
 * <ul>
 *   <li><strong>Read-Only Default</strong> - {@code @Transactional(readOnly = true)} on service classes</li>
 *   <li><strong>Write Operations</strong> - Explicit {@code @Transactional} on mutating methods</li>
 *   <li><strong>Exception Handling</strong> - Automatic rollback on unchecked exceptions</li>
 * </ul>
 * 
 * @see com.marketplace.service.impl
 * @see com.marketplace.repository
 * @see com.marketplace.mapper
 */
package com.marketplace.service;