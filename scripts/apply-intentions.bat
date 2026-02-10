@echo off
echo Applying Service Intentions to Consul...
echo =========================================

:wait_consul
curl -s http://localhost:8500/v1/status/leader | findstr "8300" >nul
if errorlevel 1 (
    echo Waiting for Consul...
    timeout /t 2 /nobreak >nul
    goto wait_consul
)

echo Consul is ready. Applying intentions...

echo 1. Allowing api-gateway to product-service...
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact -d @config/consul/intentions/api-gateway-to-product.json

echo 2. Allowing api-gateway to order-service...
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact -d @config/consul/intentions/api-gateway-to-order.json

echo 3. Allowing product-service to inventory-service...
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact -d @config/consul/intentions/product-to-inventory.json

echo 4. Allowing order-service to inventory-service...
curl -s -X PUT http://localhost:8500/v1/connect/intentions/exact -d @config/consul/intentions/order-to-inventory.json

echo.
echo =========================================
echo Service intentions applied successfully!
echo View intentions in Consul UI: http://localhost:8500/ui/dc1/intentions
