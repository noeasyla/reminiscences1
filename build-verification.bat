@echo off
echo === Memory Journal System Build Verification ===
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ Maven is not installed. Please install Maven 3.8+
    exit /b 1
)

for /f "tokens=*" %%i in ('mvn --version ^| findstr /i "apache maven"') do (
    echo ✅ Maven is installed: %%i
)

REM Check Java version
for /f "tokens=3" %%i in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%i
    set JAVA_VERSION=!JAVA_VERSION:"=!
)

echo !JAVA_VERSION! | findstr "17" >nul
if %errorlevel% equ 0 (
    echo ✅ Java version: !JAVA_VERSION!
) else (
    echo ⚠️  Java version is !JAVA_VERSION!. Recommended: Java 17
)

echo.
echo === Project Structure Check ===

set REQUIRED_DIRS=api-gateway auth-service common-lib config-server media-service memory-service search-service service-discovery

for %%d in (%REQUIRED_DIRS%) do (
    if exist "%%d" (
        echo ✅ %%d directory exists
    ) else (
        echo ❌ %%d directory missing
    )
)

set REQUIRED_FILES=pom.xml README.md .gitignore docker-compose.yml

for %%f in (%REQUIRED_FILES%) do (
    if exist "%%f" (
        echo ✅ %%f exists
    ) else (
        echo ❌ %%f missing
    )
)

echo.
echo === Maven Compilation Test ===
call mvn clean compile -q
if %errorlevel% equ 0 (
    echo ✅ Parent project compiles successfully
) else (
    echo ❌ Parent project compilation failed
    exit /b 1
)

echo.
echo === Common Library Compilation Test ===
call mvn clean compile -pl common-lib -am -q
if %errorlevel% equ 0 (
    echo ✅ Common library compiles successfully
) else (
    echo ❌ Common library compilation failed
    exit /b 1
)

echo.
echo === Property-Based Tests ===
call mvn test -pl common-lib -Dgroups=property -q
if %errorlevel% equ 0 (
    echo ✅ Property-based tests pass
) else (
    echo ⚠️  Property-based tests failed or skipped
)

echo.
echo === Build Verification Complete ===
echo.
echo Next steps:
echo 1. Start MySQL databases: docker-compose up -d mysql-auth mysql-memory mysql-media mysql-search
echo 2. Start infrastructure services:
echo    - Service Discovery: cd service-discovery ^&^& mvn spring-boot:run
echo    - Config Server: cd config-server ^&^& mvn spring-boot:run
echo 3. Start microservices:
echo    - Authentication Service: cd auth-service ^&^& mvn spring-boot:run
echo    - Memory Service: cd memory-service ^&^& mvn spring-boot:run
echo    - Media Service: cd media-service ^&^& mvn spring-boot:run
echo    - Search Service: cd search-service ^&^& mvn spring-boot:run
echo 4. Start API Gateway: cd api-gateway ^&^& mvn spring-boot:run
echo.
echo Access points:
echo   - Eureka Dashboard: http://localhost:8761
echo   - API Gateway: http://localhost:8080
echo   - Authentication Service: http://localhost:8081
echo   - Memory Service: http://localhost:8082
echo   - Media Service: http://localhost:8083
echo   - Search Service: http://localhost:8084