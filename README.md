# Memory Journal System

A full-stack Memory Journal System with Spring Cloud microservices backend, Vue.js frontend, MySQL database, and JWT authentication.

## Architecture

The system follows a microservices architecture with the following components:

### Backend Services
1. **API Gateway** (`api-gateway`) - Routes requests to appropriate services
2. **Config Server** (`config-server`) - Centralized configuration management
3. **Service Discovery** (`service-discovery`) - Eureka-based service registry
4. **Authentication Service** (`auth-service`) - User authentication and JWT management
5. **Memory Service** (`memory-service`) - Memory creation and management
6. **Media Service** (`media-service`) - Media upload and storage
7. **Search Service** (`search-service`) - Memory search and indexing

### Frontend
- **Vue.js 3** with Vite, Vue Router, and Pinia state management
- Responsive design with Vuetify or Element Plus UI framework

### Database
- **MySQL** with separate databases for each service
- Flyway for database migrations

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.2.0
- Spring Cloud 2023.0.0
- Spring Security with JWT
- Spring Data JPA
- MySQL 8.2
- Maven

### Frontend
- Vue.js 3
- Vite
- Vue Router
- Pinia
- Axios
- Vuetify/Element Plus

### Testing
- JUnit 5
- jqwik for property-based testing
- Testcontainers
- Mockito
- Spring Boot Test

## Project Structure

```
memory-journal-system/
├── pom.xml (Parent POM)
├── README.md
├── api-gateway/
├── auth-service/
├── common-lib/
├── config-server/
├── media-service/
├── memory-service/
├── search-service/
└── service-discovery/
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+ (for frontend)

### Building the Project

```bash
# Build all modules
mvn clean install

# Build specific module
mvn clean install -pl auth-service -am

# Run tests
mvn test

# Run property-based tests
mvn test -Dgroups=property
```

### Running Services

Each service can be run independently:

```bash
# Run service discovery first
cd service-discovery
mvn spring-boot:run

# Run config server
cd config-server
mvn spring-boot:run

# Run other services
cd auth-service
mvn spring-boot:run
```

## Configuration

Configuration is managed centrally via the Config Server. Each service loads its configuration from the config server based on its profile (dev, test, prod).

## Testing Strategy

The system uses a comprehensive testing strategy:

1. **Property-Based Tests**: Verify universal properties across all inputs
2. **Unit Tests**: Test individual components and methods
3. **Integration Tests**: Test service interactions and database operations
4. **End-to-End Tests**: Test complete user workflows

## API Documentation

API documentation is automatically generated using Springdoc OpenAPI and available at:
- `http://localhost:8080/swagger-ui.html` (for each service)
- `http://localhost:8761` (Eureka dashboard)

## Development Guidelines

1. Follow Java coding conventions and Spring Boot best practices
2. Write tests for all new functionality
3. Use property-based tests for algorithmic components
4. Maintain 80%+ test coverage
5. Document APIs with OpenAPI annotations
6. Use meaningful commit messages

## License

This project is licensed under the MIT License.