#!/bin/bash

echo "🚀 Starting Grails CRUD API"
echo "=========================="

# Check if gradlew exists and is executable
if [ ! -x "./gradlew" ]; then
    echo "❌ gradlew not found or not executable"
    echo "Creating gradlew..."
    gradle wrapper --gradle-version 7.6.4
    chmod +x gradlew
fi

echo "📋 Checking Java version..."
java -version 2>&1 | head -1

echo "🔨 Cleaning project..."
./gradlew clean

echo "🔧 Compiling..."
./gradlew compileGroovy

echo "🧪 Running tests..."
./gradlew test --continue || echo "⚠️  Some tests failed, continuing..."

echo ""
echo "🚀 Starting application..."
echo "Application will be available at:"
echo "  📍 http://localhost:8080/api/products"
echo "  📍 H2 Console: http://localhost:8080/dbconsole"
echo ""

# Try different ways to start the application
if ./gradlew bootRun 2>/dev/null; then
    echo "Started with bootRun"
elif ./gradlew run 2>/dev/null; then
    echo "Started with run"
else
    echo "❌ Failed to start with Gradle. Trying alternative method..."
    
    # Build JAR and run directly
    ./gradlew build -x test
    
    # Find the built JAR
    JAR_FILE=$(find build/libs -name "*.jar" | head -1)
    
    if [ -n "$JAR_FILE" ]; then
        echo "🚀 Running JAR: $JAR_FILE"
        java -jar "$JAR_FILE"
    else
        echo "❌ Could not find built JAR file"
        echo "Please check the build output for errors"
    fi
fi
