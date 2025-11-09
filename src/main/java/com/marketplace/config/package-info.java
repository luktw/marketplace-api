/**
 * Configuration Classes for the Marketplace Application.
 * 
 * <p>This package contains Spring configuration classes that set up various
 * aspects of the application including database connections, security,
 * web configuration, and API documentation.</p>
 * 
 * <h2>Configuration Categories</h2>
 * <ul>
 *   <li><strong>Database Configuration</strong> - {@link com.marketplace.config.DatabaseConfig}</li>
 *   <li><strong>Security Configuration</strong> - {@link com.marketplace.config.SecurityConfig}</li>
 *   <li><strong>Web Configuration</strong> - {@link com.marketplace.config.WebConfig}</li>
 *   <li><strong>API Documentation</strong> - {@link com.marketplace.config.SwaggerConfig}</li>
 * </ul>
 * 
 * <h2>Configuration Principles</h2>
 * <ul>
 *   <li><strong>Environment-Specific</strong> - Profile-based configuration</li>
 *   <li><strong>Externalized</strong> - Properties files for environment variables</li>
 *   <li><strong>Type-Safe</strong> - {@code @ConfigurationProperties} for complex configs</li>
 *   <li><strong>Security</strong> - Sensitive data through environment variables</li>
 * </ul>
 * 
 * <h2>Key Features</h2>
 * <ul>
 *   <li><strong>HikariCP</strong> - High-performance connection pooling</li>
 *   <li><strong>Virtual Threads</strong> - Java 21 virtual thread support enabled</li>
 *   <li><strong>CORS</strong> - Cross-origin resource sharing configuration</li>
 *   <li><strong>OpenAPI 3</strong> - Automated API documentation generation</li>
 * </ul>
 * 
 * @see org.springframework.context.annotation.Configuration
 * @see org.springframework.boot.context.properties.ConfigurationProperties
 */
package com.marketplace.config; 