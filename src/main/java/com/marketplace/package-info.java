/**
 * Marketplace Application - A comprehensive e-commerce platform built with Spring Boot 3.5.0 and Java 21.
 * 
 * <h2>Architecture Overview</h2>
 * <p>This application follows a clean layered architecture pattern:</p>
 * <ul>
 *   <li><strong>Controller Layer</strong> - REST API endpoints for HTTP request handling</li>
 *   <li><strong>Service Layer</strong> - Business logic and transaction management</li>
 *   <li><strong>Repository Layer</strong> - Data access and persistence operations</li>
 *   <li><strong>Entity Layer</strong> - JPA entities representing database tables</li>
 *   <li><strong>DTO Layer</strong> - Data transfer objects using Java 21 records</li>
 * </ul>
 * 
 * <h2>Key Features</h2>
 * <ul>
 *   <li>Customer management with geographical data</li>
 *   <li>Product catalog with category translations</li>
 *   <li>Order processing with payments and reviews</li>
 *   <li>Seller management and lead tracking</li>
 *   <li>RESTful API with comprehensive validation</li>
 * </ul>
 * 
 * <h2>Technology Stack</h2>
 * <ul>
 *   <li><strong>Java 21</strong> - Latest LTS with virtual threads and records</li>
 *   <li><strong>Spring Boot 3.5.0</strong> - Application framework</li>
 *   <li><strong>PostgreSQL</strong> - Primary database</li>
 *   <li><strong>Hibernate/JPA</strong> - ORM layer</li>
 *   <li><strong>Flyway</strong> - Database migrations</li>
 *   <li><strong>MapStruct</strong> - DTO mapping</li>
 *   <li><strong>Lombok</strong> - Code generation</li>
 * </ul>
 * 
 * @author Marketplace Development Team
 * @version 0.0.1-SNAPSHOT
 * @since 1.0
 */
package com.marketplace;