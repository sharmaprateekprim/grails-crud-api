#!/bin/bash

echo "🚀 Starting Grails CRUD API"
echo "=========================="

# Check Java version
echo "📋 Checking Java version..."
java -version 2>&1 | head -1

# Clean and build
echo "🔨 Building application..."
./gradlew clean compileGroovy

# Run tests
echo "🧪 Running tests..."
./gradlew test --continue

echo ""
echo "✅ Build and tests completed!"
echo "🚀 Starting application..."
echo ""
echo "Application will be available at:"
echo "  📍 API: http://localhost:8080/api/products"
echo "  📍 H2 Console: http://localhost:8080/dbconsole"
echo ""
echo "Sample API calls:"
echo "  GET    http://localhost:8080/api/products"
echo "  POST   http://localhost:8080/api/products"
echo "  GET    http://localhost:8080/api/products/1"
echo "  PUT    http://localhost:8080/api/products/1"
echo "  DELETE http://localhost:8080/api/products/1"
echo "  GET    http://localhost:8080/api/products/search?q=iPhone"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

# Start the application
./gradlew bootRun
