# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 4.0.2 application using Java 21, built with Maven. The project is a "persons" service that implements **Domain-Driven Design (DDD)** principles with a clean, layered architecture.

**Base package**: `com.dppware.service.persons`

## Build and Development Commands

### Build and Test
```bash
# Build the project
./mvnw clean install

# Run tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=PersonsApplicationTests

# Run the application
./mvnw spring-boot:run

# Build without tests (faster)
./mvnw clean package -DskipTests
```

### Maven Wrapper
This project uses Maven Wrapper (`mvnw`/`mvnw.cmd`), so Maven doesn't need to be installed globally. Always use `./mvnw` instead of `mvn`.

## Architecture

This application follows **Domain-Driven Design (DDD)** principles with a hexagonal/clean architecture approach.

### Technology Stack
- **Spring Boot 4.0.2** - Application framework
- **Spring Data JPA** - Persistence layer
- **Spring Web MVC** - REST API layer
- **Spring Validation** - Bean validation
- **Hibernate 7.2.1** - ORM implementation
- **H2 Database** - In-memory database for development
- **Java 21** - Target Java version
- **JUnit 5** - Testing framework
- **MockMvc** - REST API testing

### DDD Layered Architecture

#### 1. Domain Layer (`domain/`)
Pure business logic with no framework dependencies.

**`domain/model/person/`**
- `Person.java` - Aggregate root with business methods
  - Factory methods: `create()`, `reconstitute()`
  - Business methods: `updateName()`, `updateEmail()`, `updatePhoneNumber()`, `updateAddress()`, `markAsDeleted()`
  - Domain event management
  - No public setters (encapsulation)
- `PersonId.java` - ID value object with validation
- `Email.java` - Email value object with validation and normalization
- `PersonName.java` - Name value object with `fullName()` method
- `PhoneNumber.java` - Phone number value object with validation
- `Address.java` - Structured address value object (street, city, state, postalCode, country)
- `PersonRepository.java` - Domain repository interface (uses domain types)

**`domain/event/`**
- `DomainEvent.java` - Base interface for domain events
- `PersonCreatedEvent.java` - Published when person is created
- `PersonUpdatedEvent.java` - Published when person is updated
- `PersonDeletedEvent.java` - Published when person is deleted

#### 2. Application Layer (`application/`)
Orchestrates use cases and coordinates domain objects.

**`application/service/`**
- `PersonApplicationService.java` - Main application service
  - Orchestrates CRUD operations
  - Transaction management (`@Transactional`)
  - Email uniqueness validation
  - Domain event publishing
- `PersonEventPublisher.java` - Event publisher interface

**`application/dto/`**
- `request/CreatePersonRequest.java` - DTO for creating persons
- `request/UpdatePersonRequest.java` - DTO for updating persons
- `request/AddressDto.java` - DTO for address data
- `response/PersonResponse.java` - DTO for person responses
- `response/AddressResponse.java` - DTO for address responses

**`application/mapper/`**
- `PersonMapper.java` - Converts between domain models and DTOs

#### 3. Infrastructure Layer (`infrastructure/`)
Technical implementation details.

**`infrastructure/persistence/`**
- `PersonJpaEntity.java` - JPA entity (separate from domain model)
- `AddressEmbeddable.java` - Embeddable address for JPA
- `PersonJpaRepository.java` - Spring Data JPA repository interface
- `PersonRepositoryImpl.java` - Implementation of domain `PersonRepository`
- `PersonEntityMapper.java` - Converts between domain `Person` and `PersonJpaEntity`

**`infrastructure/event/`**
- `SpringEventPublisher.java` - Spring's `ApplicationEventPublisher` adapter

#### 4. Presentation Layer (`presentation/`)
REST API endpoints and error handling.

**`presentation/rest/`**
- `PersonController.java` - Thin REST controller
  - Uses DTOs for request/response
  - Delegates to `PersonApplicationService`
  - Uses `@Valid` for validation
  - Returns proper HTTP status codes
- `GlobalExceptionHandler.java` - Global exception handling
  - Handles `IllegalArgumentException` (domain errors)
  - Handles `MethodArgumentNotValidException` (validation errors)
  - Returns structured error responses

## Key Design Patterns

### Separation of Concerns
- **Domain Model** (`Person`): Pure business logic, no JPA annotations
- **Persistence Model** (`PersonJpaEntity`): JPA-specific, database concerns
- **DTOs**: API contracts, validation annotations

### Value Objects
All primitives are wrapped in value objects:
- Type safety (can't accidentally pass ID as email)
- Encapsulated validation
- Explicit domain concepts

### Aggregate Root
`Person` is an aggregate root that:
- Enforces invariants (name and email required)
- Manages domain events
- Provides business methods (not just setters)

### Domain Events
Events are registered when business operations occur:
- `PersonCreatedEvent` - When a person is created
- `PersonUpdatedEvent` - When a person is updated
- `PersonDeletedEvent` - When a person is deleted

Events are published through `PersonEventPublisher` and cleared after publishing.

### Repository Pattern
- Domain interface (`PersonRepository`) uses domain types
- Infrastructure implementation (`PersonRepositoryImpl`) handles persistence
- Mapper converts between domain and persistence models

## Database Schema

**Table: `persons`**
```sql
id BIGINT AUTO_INCREMENT PRIMARY KEY
first_name VARCHAR(255) NOT NULL
last_name VARCHAR(255) NOT NULL
email VARCHAR(255) NOT NULL UNIQUE
phone_number VARCHAR(255)
street VARCHAR(255)
city VARCHAR(255)
state VARCHAR(255)
postal_code VARCHAR(50)
country VARCHAR(255)
created_at TIMESTAMP NOT NULL
updated_at TIMESTAMP NOT NULL
```

Schema and seed data are in:
- `src/main/resources/schema.sql`
- `src/main/resources/data.sql`

## REST API Endpoints

Base URL: `http://localhost:8080/api/persons`

### Endpoints
- `GET /api/persons` - Get all persons
- `GET /api/persons/{id}` - Get person by ID
- `GET /api/persons/email/{email}` - Get person by email
- `POST /api/persons` - Create new person
- `PUT /api/persons/{id}` - Update person
- `DELETE /api/persons/{id}` - Delete person

### Example Request (Create Person)
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "phoneNumber": "+15550101",
  "address": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "postalCode": "10001",
    "country": "USA"
  }
}
```

### Example Response
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "fullName": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+15550101",
  "address": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "postalCode": "10001",
    "country": "USA"
  },
  "createdAt": "2026-02-04T11:00:00",
  "updatedAt": "2026-02-04T11:00:00"
}
```

## Validation Rules

### DTO Validation (Bean Validation)
- First name: required, not blank
- Last name: required, not blank
- Email: required, valid email format
- Phone number: optional, must match pattern `^[+]?[0-9\s\-()]{7,20}$`
- Address street: required
- Address city: required
- Address country: required
- Address state, postal code: optional

### Domain Validation
- Email: normalized to lowercase, validated with regex
- Person name: max 100 characters each
- Phone number: validated for format
- ID: must be positive

## Testing

The project includes comprehensive integration tests in `PersonsApplicationTests.java`:

**Test Coverage (20 tests):**
- GET endpoint tests (5)
- POST endpoint tests (7)
- PUT endpoint tests (4)
- DELETE endpoint tests (2)
- Validation and error handling tests

**Testing Approach:**
- Uses `@SpringBootTest` with full application context
- Uses `MockMvc` for HTTP testing
- Uses `@Transactional` for test isolation
- Tests both happy paths and error scenarios
- Validates JSON responses with JSONPath

**Run tests:**
```bash
./mvnw test
```

## Development Guidelines

### When Adding New Features
1. Start in the **domain layer** - add value objects, business methods
2. Update the **application layer** - add DTOs, service methods
3. Update the **infrastructure layer** - add persistence mappings if needed
4. Update the **presentation layer** - add REST endpoints
5. Add tests covering all scenarios

### Domain Model Rules
- Keep `Person` aggregate free of framework annotations
- Add business logic as methods on `Person`, not in services
- Use value objects for all primitives
- Register domain events for important business operations
- Enforce invariants in the aggregate

### Testing Guidelines
- Write integration tests for all endpoints
- Test validation errors
- Test domain errors (duplicate email, not found, etc.)
- Test both happy paths and error scenarios
- Use meaningful test names (`shouldCreatePersonWithValidData`)

## H2 Console

When running the application, access the H2 console at:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:personsdb`
- Username: `sa`
- Password: (empty)

## Main Application Class

The main application class is `PersonsApplication.java` located at `src/main/java/com/dppware/service/persons/PersonsApplication.java`.
