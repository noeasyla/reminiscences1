#!/bin/bash

echo "=== Memory Journal System Build Verification ==="
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.8+"
    exit 1
fi

echo "✅ Maven is installed: $(mvn --version | head -1)"

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2)
if [[ $JAVA_VERSION != 17* ]]; then
    echo "⚠️  Java version is $JAVA_VERSION. Recommended: Java 17"
else
    echo "✅ Java version: $JAVA_VERSION"
fi

# Check project structure
echo ""
echo "=== Project Structure Check ==="

REQUIRED_DIRS=("api-gateway" "auth-service" "common-lib" "config-server" 
               "media-service" "memory-service" "search-service" "service-discovery")

for dir in "${REQUIRED_DIRS[@]}"; do
    if [ -d "$dir" ]; then
        echo "✅ $dir directory exists"
    else
        echo "❌ $dir directory missing"
    fi
done

# Check required files
REQUIRED_FILES=("pom.xml" "README.md" ".gitignore" "docker-compose.yml")

for file in "${REQUIRED_FILES[@]}"; do
    if [ -f "$file" ]; then
        echo "✅ $file exists"
    else
        echo "❌ $file missing"
    fi
done

# Try to compile the parent project
echo ""
echo "=== Maven Compilation Test ==="
if mvn clean compile -q; then
    echo "✅ Parent project compiles successfully"
else
    echo "❌ Parent project compilation failed"
    exit 1
fi

# Try to compile common-lib
echo ""
echo "=== Common Library Compilation Test ==="
if mvn clean compile -pl common-lib -am -q; then
    echo "✅ Common library compiles successfully"
else
    echo "❌ Common library compilation failed"
    exit 1
fi

# Run property tests
echo ""
echo "=== Property-Based Tests ==="
if mvn test -pl common-lib -Dgroups=property -q; then
    echo "✅ Property-based tests pass"
else
    echo "⚠️  Property-based tests failed or skipped"
fi

echo ""
echo "=== Build Verification Complete ==="
echo ""
echo "Next steps:"
echo "1. Start MySQL databases: docker-compose up -d mysql-auth mysql-memory mysql-media mysql-search"
echo "2. Start infrastructure services:"
echo "   - Service Discovery: cd service-discovery && mvn spring-boot:run"
echo "   - Config Server: cd config-server && mvn spring-boot:run"
echo "3. Start microservices:"
echo "   - Authentication Service: cd auth-service && mvn spring-boot:run"
echo "   - Memory Service: cd memory-service && mvn spring-boot:run"
echo "   - Media Service: cd media-service && mvn spring-boot:run"
echo "   - Search Service: cd search-service && mvn spring-boot:run"
echo "4. Start API Gateway: cd api-gateway && mvn spring-boot:run"
echo ""
echo "Access points:"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - API Gateway: http://localhost:8080"
echo "  - Authentication Service: http://localhost:8081"
echo "  - Memory Service: http://localhost:8082"
echo "  - Media Service: http://localhost:8083"
echo "  - Search Service: http://localhost:8084"