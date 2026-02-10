#!/bin/bash

echo "=========================================="
echo "Consul Connect Service Mesh Documentation"
echo "=========================================="
echo ""

# Check if Python is available
if command -v python3 &> /dev/null; then
    echo "Starting documentation server with Python..."
    echo ""
    echo "Documentation will be available at:"
    echo "  http://localhost:3000"
    echo ""
    echo "Press Ctrl+C to stop the server"
    echo ""
    cd docs && python3 -m http.server 3000
elif command -v python &> /dev/null; then
    echo "Starting documentation server with Python..."
    echo ""
    echo "Documentation will be available at:"
    echo "  http://localhost:3000"
    echo ""
    echo "Press Ctrl+C to stop the server"
    echo ""
    cd docs && python -m http.server 3000
else
    echo "Python not found!"
    echo ""
    echo "Please install Python or use one of these alternatives:"
    echo ""
    echo "Option 1: Install docsify-cli (requires Node.js)"
    echo "  npm install -g docsify-cli"
    echo "  cd docs && docsify serve"
    echo ""
    echo "Option 2: Use Docker"
    echo "  docker run -it -p 3000:3000 -v \$(pwd)/docs:/docs node:alpine sh -c \"npm install -g docsify-cli && docsify serve /docs\""
    echo ""
    echo "Option 3: Use VS Code Live Server extension"
    echo "  Right-click docs/index.html and select 'Open with Live Server'"
    echo ""
    exit 1
fi
