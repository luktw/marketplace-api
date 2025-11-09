/**
 * Repository Layer for Data Access in the Marketplace Application.
 * 
 * <p>This package contains Spring Data JPA repositories that provide data access
 * operations for entities. Repositories abstract database operations and provide
 * a clean interface for data persistence.</p>
 * 
 * <h2>Repository Design</h2>
 * <ul>
 *   <li><strong>Spring Data JPA</strong> - Extending {@code JpaRepository} for CRUD operations</li>
 *   <li><strong>Query Methods</strong> - Derived queries from method names</li>
 *   <li><strong>Custom Queries</strong> - {@code @Query} annotations for complex operations</li>
 *   <li><strong>Pagination Support</strong> - Built-in {@code Pageable} parameter support</li>
 *   <li><strong>Transaction Support</strong> - Automatic transaction management</li>
 * </ul>
 * 
 * <h2>Query Strategies</h2>
 * <ul>
 *   <li><strong>Method Name Queries</strong> - {@code findByPropertyName} patterns</li>
 *   <li><strong>JPQL Queries</strong> - Custom {@code @Query} annotations</li>
 *   <li><strong>Native Queries</strong> - When JPQL is insufficient</li>
 *   <li><strong>Specifications</strong> - Dynamic query building (if needed)</li>
 * </ul>
 * 
 * <h2>Performance Considerations</h2>
 * <ul>
 *   <li><strong>Lazy Loading</strong> - Entities configured with {@code FetchType.LAZY}</li>
 *   <li><strong>Pagination</strong> - All list methods support {@code Pageable}</li>
 *   <li><strong>Query Optimization</strong> - Fetch joins for avoiding N+1 problems</li>
 *   <li><strong>Indexing</strong> - Database indexes defined in Flyway migrations</li>
 * </ul>
 * 
 * @see com.marketplace.entity
 * @see com.marketplace.service
 * @see org.springframework.data.jpa.repository.JpaRepository
 */
package com.marketplace.repository; 