@echo off
echo ==========================================
echo Consul Connect Service Mesh Teardown
echo ==========================================
echo.

set /p confirm="This will stop and remove all containers. Continue? (y/N) "
if /i not "%confirm%"=="y" (
    echo Teardown cancelled.
    exit /b 0
)

echo.
echo Stopping services...
docker-compose down

echo.
set /p remove_volumes="Remove all data volumes? This will delete all stored data. (y/N) "
if /i "%remove_volumes%"=="y" (
    echo Removing volumes...
    docker-compose down -v
    echo [OK] All data removed
) else (
    echo [!] Data volumes preserved
)

echo.
set /p remove_images="Remove Docker images? This will require rebuilding on next start. (y/N) "
if /i "%remove_images%"=="y" (
    echo Removing images...
    docker-compose down --rmi local
    echo [OK] Images removed
) else (
    echo [!] Images preserved
)

echo.
echo ==========================================
echo Teardown Complete!
echo ==========================================
echo.
echo To start again, run:
echo   setup.bat
echo   or
echo   start.bat
echo ==========================================
