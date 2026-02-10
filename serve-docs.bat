@echo off
echo ==========================================
echo Consul Connect Service Mesh Documentation
echo ==========================================
echo.

REM Check if Python is available
python --version >nul 2>&1
if errorlevel 1 (
    echo Python not found!
    echo.
    echo Please install Python or use one of these alternatives:
    echo.
    echo Option 1: Install docsify-cli (requires Node.js^)
    echo   npm install -g docsify-cli
    echo   cd docs
    echo   docsify serve
    echo.
    echo Option 2: Use Docker
    echo   docker run -it -p 3000:3000 -v %cd%/docs:/docs node:alpine sh -c "npm install -g docsify-cli && docsify serve /docs"
    echo.
    echo Option 3: Use VS Code Live Server extension
    echo   Right-click docs/index.html and select 'Open with Live Server'
    echo.
    exit /b 1
)

echo Starting documentation server with Python...
echo.
echo Documentation will be available at:
echo   http://localhost:3000
echo.
echo Press Ctrl+C to stop the server
echo.

cd docs
python -m http.server 3000
