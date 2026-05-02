# Spring Cloud Config Server

## Overview
The Config Server provides centralized configuration management for all microservices in the Memory Journal System. It supports environment-specific configurations (dev, test, prod) and dynamic configuration refresh.

## Configuration Structure

### Directory Structure
```
config-server/src/main/resources/config/
├── auth-service-dev.yml
├── auth-service-test.yml
├── auth-service-prod.yml
├── memory-service-dev.yml
├── memory-service-test.yml
├── memory-service-prod.yml
├── media-service-dev.yml
├── media-service-test.yml
├── media-service-prod.yml
├── search-service-dev.yml
├── search-service-test.yml
├── search-service-prod.yml
├── api-gateway-dev.yml
├── api-gateway-test.yml
├── api-gateway-prod.yml
├── service-discovery-dev.yml
├── service-discovery-test.yml
└── service-discovery-prod.yml
```

### Environment Profiles
- **dev**: Development environment with debug logging and local resources
- **test**: Test environment with test databases and minimal logging
- **prod**: Production environment with externalized configuration, security, and monitoring

## Configuration Refresh Mechanism

### How It Works
1. **Spring Cloud Config Server**: Serves configuration files from the `config` directory
2. **Spring Cloud Bus**: Uses RabbitMQ to broadcast configuration change events
3. **Actuator Refresh Endpoint**: `/actuator/refresh` endpoint on each service
4. **Bus Refresh Endpoint**: `/actuator/bus-refresh` endpoint on config-server

### Refresh Endpoints
- **Refresh single service**: `POST /actuator/refresh` on the target service
- **Refresh all services**: `POST /actuator/bus-refresh` on config-server
- **Refresh specific service**: `POST /actuator/bus-refresh/{destination}` where destination is `service-name:port`

### Manual Refresh Example
```bash
# Refresh auth-service configuration
curl -X POST http://localhost:8081/actuator/refresh

# Refresh all services via config-server
curl -X POST http://localhost:8888/actuator/bus-refresh

# Refresh specific service
curl -X POST http://localhost:8888/actuator/bus-refresh/auth-service:8081
```

### Automatic Refresh with Git Webhooks
When using Git backend (configured in `application.yml`):
1. Push configuration changes to Git repository
2. Git webhook calls config-server refresh endpoint
3. Config-server broadcasts refresh event to all services via Spring Cloud Bus

## Service Configuration

### Bootstrap Configuration
Each service has a `bootstrap.yml` file that:
1. Connects to config-server at startup
2. Specifies the service name and profile
3. Configures retry logic for config-server connectivity
4. Enables refresh endpoints

### Example bootstrap.yml
```yaml
spring:
  application:
    name: auth-service
  cloud:
    config:
      uri: http://localhost:8888
      fail-fast: true
      retry:
        max-attempts: 6
        initial-interval: 1000
        multiplier: 1.1
        max-interval: 2000
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}
```

## Security

### Config Server Security
- Basic authentication: `configuser:configpass` (default, change in production)
- Config encryption support for sensitive values
- Environment variable overrides for credentials

### Service-to-Config-Server Authentication
Services authenticate with config-server using:
- Basic authentication credentials from environment variables
- Retry mechanism for connection failures

## Monitoring and Health Checks

### Config Server Endpoints
- `GET /actuator/health`: Health check
- `GET /actuator/info`: Server information
- `GET /actuator/env`: Configuration environment
- `POST /actuator/refresh`: Refresh configuration (single instance)
- `POST /actuator/bus-refresh`: Broadcast refresh to all services

### Service Configuration Endpoints
Each service exposes:
- `GET /actuator/health`: Health check with config-server status
- `GET /actuator/info`: Service information with configuration metadata
- `POST /actuator/refresh`: Refresh service configuration

## Deployment Considerations

### Production Configuration
1. **Externalize sensitive data**: Use environment variables for passwords, API keys
2. **Enable encryption**: Configure JKS keystore for configuration encryption
3. **Use Git backend**: Store configurations in version-controlled Git repository
4. **Enable security**: Change default credentials and enable HTTPS
5. **Configure monitoring**: Enable Prometheus metrics and logging

### Environment Variables
```bash
# Config Server
CONFIG_USERNAME=admin
CONFIG_PASSWORD=secure-password
CONFIG_ENCRYPTION_KEY=your-encryption-key
KEYSTORE_PASSWORD=keystore-password
KEYSTORE_SECRET=keystore-secret

# Service Configuration
SPRING_PROFILES_ACTIVE=prod
CONFIG_LABEL=main
EUREKA_URL=http://eureka-prod:8761/eureka/
DB_URL=jdbc:mysql://mysql-prod:3306/database
DB_USERNAME=produser
DB_PASSWORD=prodpass123
```

## Troubleshooting

### Common Issues
1. **Config-server not reachable**: Check network connectivity and firewall rules
2. **Configuration not loading**: Verify service name matches config file name
3. **Refresh not working**: Ensure Spring Cloud Bus and RabbitMQ are running
4. **Authentication failures**: Verify credentials in bootstrap.yml

### Logging
Enable debug logging for configuration issues:
```yaml
logging:
  level:
    org.springframework.cloud.config: DEBUG
    org.springframework.cloud.bootstrap: DEBUG
```

## Dependencies
- Spring Cloud Config Server
- Spring Cloud Bus (RabbitMQ)
- Spring Cloud Netflix Eureka Client
- Spring Boot Actuator
- Spring Security