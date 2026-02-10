@echo off
echo ==========================================
echo Consul Connect Service Mesh Setup
echo ==========================================
echo.

REM Check Docker
docker --version >nul 2>&1
if errorlevel 1 (
    echo [X] Docker is not installed
    echo     Please install Docker Desktop from https://www.docker.com/products/docker-desktop
    exit /b 1
)
echo [OK] Docker is installed

REM Check if Docker is running
docker info >nul 2>&1
if errorlevel 1 (
    echo [X] Docker is not running
    echo     Please start Docker Desktop and try again
    exit /b 1
)
echo [OK] Docker is running

REM Check Docker Compose
docker-compose --version >nul 2>&1
if errorlevel 1 (
    echo [X] Docker Compose is not installed
    exit /b 1
)
echo [OK] Docker Compose is installed

echo.
echo ==========================================
echo Starting Services
echo ==========================================
echo.

echo Building Docker images (this may take 5-10 minutes on first run)...
docker-compose build

echo.
echo Starting services...
docker-compose up -d

echo.
echo Waiting for services to be healthy (30 seconds)...
timeout /t 30 /nobreak >nul

echo.
echo ==========================================
echo Verifying Services
echo ==========================================
echo.

REM Check Consul
curl -s http://localhost:8500/v1/status/leader | findstr "8300" >nul
if errorlevel 1 (
    echo [X] Consul is not responding
) else (
    echo [OK] Consul is running
)

REM Check API Gateway
curl -s http://localhost:8080/health | findstr "UP" >nul
if errorlevel 1 (
    echo [!] API Gateway is not ready yet (may need more time)
) else (
    echo [OK] API Gateway is running
)

echo.
echo ==========================================
echo Setup Complete!
echo ==========================================
echo.
echo Access Points:
echo   - Consul UI:        http://localhost:8500
echo   - API Gateway:      http://localhost:8080
echo   - Prometheus:       http://localhost:9090
echo   - Jaeger UI:        http://localhost:16686
echo   - Grafana:          http://localhost:3000 (admin/admin)
echo.
echo Quick Test:
echo   curl http://localhost:8080/products
echo.
echo Apply Service Mesh Configurations:
echo   scripts\apply-intentions.bat
echo   scripts\apply-traffic-config.bat
echo.
echo View Logs:
echo   docker-compose logs -f [service-name]
echo.
echo Stop Services:
echo   docker-compose down
echo.
echo For more information, see README.md
echo ==========================================
