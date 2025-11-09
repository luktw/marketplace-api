# Marketplace Application

A comprehensive e-commerce marketplace REST API built with **Java 21** and **Spring Boot 3.5.7**, featuring modern Java patterns, virtual threads, and robust data management.

## Overview

This application provides a complete marketplace backend system for managing customers, orders, products, sellers, reviews, and geolocation data. It's designed with a clean architecture, comprehensive testing, and production-ready configurations.

## Technology Stack

- **Java 21** with Virtual Threads for improved concurrency
- **Spring Boot 3.5.7**
- **Spring Data JPA** with Hibernate
- **PostgreSQL** (Production) / **H2** (Development)
- **Flyway** for database migrations
- **MapStruct** for entity-DTO mapping
- **Lombok** for boilerplate reduction
- **Gradle** for build management
- **JaCoCo** for test coverage reporting
- **Springdoc OpenAPI** for API documentation
- **TestContainers** for integration testing

## Architecture

### Layered Architecture
```
Controllers → Services → Repositories → Entities
     ↓         ↓           ↓           ↓
   DTOs  →  Validators →  Entities  →  Database
```

### Design Patterns
- **Constructor Injection**: All dependencies injected via constructors
- **Service Interface Pattern**: Clean separation of interface and implementation
- **DTO Pattern**: Request/Response DTOs for data transfer
- **Repository Pattern**: Spring Data JPA repositories
- **Mapper Pattern**: MapStruct for entity-DTO conversions
- **Generic CRUD Operations**: Base interfaces for common operations

## Domain Model

The application manages the following entities:

- **Customers**: Customer information and location
- **Orders**: Order lifecycle management with multiple statuses
- **OrderItems**: Individual items within orders
- **OrderPayments**: Payment information with installments support
- **OrderReviews**: Customer reviews and ratings
- **Products**: Product catalog with dimensions and categories
- **ProductCategoryTranslation**: Multi-language category support
- **Sellers**: Seller information and location
- **Geolocation**: Geographic data for zip codes
- **LeadQualified** & **LeadClosed**: CRM lead management

## Features

### API Capabilities
- Full CRUD operations for all entities
- Paginated list endpoints
- UUID-based entity identification
- Comprehensive validation
- Structured API responses with `ApiResponse` wrapper
- RESTful API design

### Java 21 Features
- **Virtual Threads**: Enabled for improved I/O concurrency
- **Records**: Used for DTOs with compact constructors
- **Modern Stream API**: Using `.toList()` instead of collectors
- **Pattern Matching**: Enhanced switch expressions

### Database Management
- **Flyway Migrations**: Version-controlled schema management
- **UUID Primary Keys**: Better distributed system support
- **Foreign Key Constraints**: Referential integrity
- **HikariCP Connection Pool**: Optimized connection management

## Getting Started

### Prerequisites
- Java 21 or higher
- PostgreSQL (for production)
- Gradle (wrapper included)

### Environment Variables
For production profile:
```bash
export DB_USERNAME=marketplace_user
export DB_PASSWORD=marketplace_pass
```

### Running the Application

#### Development Mode (H2 In-Memory Database)
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Access H2 Console: `http://localhost:8080/h2-console`

#### Production Mode (PostgreSQL)
```bash
# Start PostgreSQL
docker run -d \
  --name marketplace-postgres \
  -e POSTGRES_DB=marketplace_db \
  -e POSTGRES_USER=marketplace_user \
  -e POSTGRES_PASSWORD=marketplace_pass \
  -p 5432:5432 \
  postgres:15

# Run application
./gradlew bootRun --args='--spring.profiles.active=prod'
```

### Building the Application
```bash
./gradlew clean build
```

## Testing

### Running Tests
```bash
# Run all tests
./gradlew test

# Run tests with coverage report
./gradlew clean test jacocoTestReport

# Run tests with coverage verification
./gradlew testCoverage
```

### Test Coverage
- **Target Coverage**: 80% overall, 75% per class
- **Test Types**:
  - Unit tests for services (30 test files)
  - Repository tests with `@DataJpaTest`
  - Controller tests with `@WebMvcTest`
  - Integration tests with TestContainers
- **Coverage Report**: Available at `build/jacocoHtml/index.html`

### Test Strategy
- **Service Layer**: Mockito for unit testing with mocked dependencies
- **Repository Layer**: In-memory H2 database for integration tests
- **Controller Layer**: MockMvc for web layer testing
- **Validators**: Comprehensive validation logic testing

## API Documentation

### Swagger UI
Access interactive API documentation:
- **Development**: `http://localhost:8080/swagger-ui/index.html`
- **API Docs JSON**: `http://localhost:8080/v3/api-docs`

### Main Endpoints

#### Customers
```
GET    /api/v1/customers          # List customers (paginated)
GET    /api/v1/customers/{id}     # Get customer by ID
POST   /api/v1/customers          # Create customer
PUT    /api/v1/customers/{id}     # Update customer
DELETE /api/v1/customers/{id}     # Delete customer
```

#### Orders
```
GET    /api/v1/orders             # List orders (paginated)
GET    /api/v1/orders/{id}        # Get order by ID
POST   /api/v1/orders             # Create order
PUT    /api/v1/orders/{id}        # Update order
DELETE /api/v1/orders/{id}        # Delete order
```

#### Products
```
GET    /api/v1/products           # List products (paginated)
GET    /api/v1/products/{id}      # Get product by ID
POST   /api/v1/products           # Create product
PUT    /api/v1/products/{id}      # Update product
DELETE /api/v1/products/{id}      # Delete product
```

## Configuration

### Application Profiles

#### Default (`application.properties`)
- PostgreSQL database
- Virtual threads enabled
- HikariCP connection pool (20 max connections)
- Flyway migrations enabled
- Baseline on migrate

#### Development (`application-dev.properties`)
- H2 in-memory database
- H2 console enabled at `/h2-console`
- SQL logging enabled
- Auto-schema validation

#### Production (`application-prod.properties`)
- PostgreSQL with environment variables
- Optimized connection pooling
- SQL logging disabled

### Virtual Threads Configuration
Virtual threads are automatically enabled:
```properties
spring.threads.virtual.enabled=true
```

This provides better scalability for I/O-bound operations without the complexity of reactive programming.

### Database Configuration
```properties
# Connection Pool (HikariCP)
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
```

## Security

**Note**: Spring Security is currently disabled in this version (dependency commented out in [build.gradle:30](build.gradle#L30)).

Security features ready for implementation:
- Stateless session management
- JWT-ready architecture
- CORS configuration in `WebConfig`
- Profile-based security configuration

## Code Quality

### Standards
- Constructor injection only (no field/setter injection)
- Service interface pattern with implementation classes
- DTOs for all API requests/responses
- Proper transaction boundaries in service layer
- Comprehensive error handling with `GlobalExceptionHandler`
- Package-level documentation with `package-info.java`

### Exception Handling
- Custom `NotFoundException` for missing entities
- Global exception handler with structured error responses
- Validation error handling with detailed messages

### Validation
- Jakarta Bean Validation (`@Valid`) on DTOs
- Custom validators (e.g., `OrderValidator`)
- Business logic validation in service layer
- Record compact constructors for DTO validation

## Project Structure

```
src/main/java/com/marketplace/
├── config/              # Configuration classes
├── controller/          # REST controllers
├── dto/                 # Data Transfer Objects
│   ├── request/        # Request DTOs
│   └── response/       # Response DTOs
├── entity/             # JPA entities
├── exception/          # Custom exceptions and handlers
├── mapper/             # MapStruct mappers
├── repository/         # Spring Data repositories
├── service/            # Service interfaces and implementations
│   ├── impl/          # Service implementations
│   └── validator/     # Business validators
└── MarketplaceApplication.java

src/main/resources/
├── db/migration/       # Flyway migration scripts
└── application*.properties

src/test/java/com/marketplace/
├── controller/         # Controller tests
├── integration/        # Integration tests
├── repository/         # Repository tests
└── service/           # Service tests
```

## Database Schema

The database schema is managed through Flyway migrations. Key tables:

- `customers` - Customer information
- `orders` - Order headers with status tracking
- `order_items` - Order line items
- `order_payments` - Payment details with installments
- `order_reviews` - Customer reviews
- `products` - Product catalog
- `product_category_name_translation` - Category translations
- `sellers` - Seller information
- `geolocation` - Geographic data
- `closed_deals` - Closed lead tracking
- `qualified_leads` - Qualified lead tracking

All tables use UUID primary keys for better distributed system compatibility.

## Performance Considerations

- **Virtual Threads**: Improved throughput for I/O operations
- **Connection Pooling**: HikariCP with optimized settings
- **Pagination**: All list endpoints support pagination
- **Database Indexing**: Strategic indexes on foreign keys
- **Lazy Loading**: JPA relationships configured appropriately

## Development Workflow

### Code Changes
1. Update entity/service/controller as needed
2. Add/update tests
3. Run tests locally: `./gradlew test`
4. Check coverage: `./gradlew jacocoTestReport`
5. Build: `./gradlew clean build`

### Database Changes
1. Create new Flyway migration: `V{version}__Description.sql`
2. Place in `src/main/resources/db/migration/`
3. Test migration with dev profile
4. Verify schema with production profile

## Troubleshooting

### Common Issues

**Port already in use**
```bash
# Check what's using port 8080
lsof -i :8080

# Change port in application.properties
server.port=8081
```

**Database connection failed**
- Verify PostgreSQL is running
- Check credentials in environment variables
- Verify database exists: `marketplace_db`

**Flyway migration failed**
```bash
# Repair Flyway metadata
./gradlew flywayRepair

# Clean and migrate (destructive)
./gradlew flywayClean flywayMigrate
```

**Tests failing**
- Ensure no other instance is running
- Check H2 database configuration
- Clear build cache: `./gradlew clean`

## Future Enhancements

- Enable Spring Security with JWT authentication
- Add Redis caching layer
- Implement event-driven architecture with Spring Events
- Add monitoring with Actuator and Prometheus
- Implement rate limiting
- Add API versioning strategy
- Implement audit logging
- Add Docker Compose for local development
- Implement CI/CD pipeline

## Contributing

### Code Style
- Follow Java 21 best practices
- Use constructor injection
- Write tests for all new features
- Maintain 80% code coverage
- Use meaningful variable and method names
- Add JavaDoc for public APIs

### Pull Request Process
1. Create feature branch
2. Implement changes with tests
3. Ensure all tests pass
4. Update documentation if needed
5. Submit PR with clear description

## License

This project is part of a marketplace application development exercise.

---

**Built with Java 21 and Spring Boot 3.5.7**
