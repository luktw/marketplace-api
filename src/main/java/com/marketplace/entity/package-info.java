/**
 * JPA Entity Classes for the Marketplace Database Schema.
 * 
 * <p>This package contains all JPA entity classes that represent database tables
 * and their relationships. The entities are designed to support a comprehensive
 * e-commerce marketplace with customers, sellers, products, and orders.</p>
 * 
 * <h2>Entity Relationships</h2>
 * <ul>
 *   <li><strong>Customer-Order</strong> - One-to-many relationship</li>
 *   <li><strong>Order-OrderItem</strong> - One-to-many composition</li>
 *   <li><strong>Order-OrderPayment</strong> - One-to-many for multiple payment methods</li>
 *   <li><strong>Order-OrderReview</strong> - One-to-one relationship</li>
 *   <li><strong>Product-OrderItem</strong> - Many-to-one for product sales</li>
 *   <li><strong>Seller-OrderItem</strong> - Many-to-one for seller fulfillment</li>
 * </ul>
 * 
 * <h2>Design Principles</h2>
 * <ul>
 *   <li><strong>UUID Primary Keys</strong> - Using {@code GenerationType.UUID} for distributed systems</li>
 *   <li><strong>Composite Keys</strong> - Using {@code @IdClass} for order items and payments</li>
 *   <li><strong>Lazy Loading</strong> - {@code FetchType.LAZY} for performance optimization</li>
 *   <li><strong>Lombok Integration</strong> - {@code @Data}, {@code @Builder} for reduced boilerplate</li>
 *   <li><strong>Validation</strong> - Jakarta Bean Validation constraints where appropriate</li>
 * </ul>
 * 
 * <h2>Database Mapping Strategy</h2>
 * <ul>
 *   <li><strong>Table Naming</strong> - Explicit {@code @Table} annotations with database names</li>
 *   <li><strong>Column Mapping</strong> - Explicit {@code @Column} annotations for clarity</li>
 *   <li><strong>Precision Control</strong> - Decimal precision for monetary values</li>
 *   <li><strong>Foreign Keys</strong> - Explicit {@code @JoinColumn} with {@code insertable=false, updatable=false}</li>
 * </ul>
 * 
 * <h2>Core Entities</h2>
 * <ul>
 *   <li>{@link com.marketplace.entity.Customer} - Customer information and location</li>
 *   <li>{@link com.marketplace.entity.Seller} - Seller information and business data</li>
 *   <li>{@link com.marketplace.entity.Product} - Product catalog with categories</li>
 *   <li>{@link com.marketplace.entity.Order} - Order information and status tracking</li>
 *   <li>{@link com.marketplace.entity.OrderItem} - Individual items within orders</li>
 *   <li>{@link com.marketplace.entity.OrderPayment} - Payment information for orders</li>
 *   <li>{@link com.marketplace.entity.OrderReview} - Customer reviews and ratings</li>
 * </ul>
 * 
 * @see com.marketplace.repository
 * @see javax.persistence
 */
package com.marketplace.entity; 