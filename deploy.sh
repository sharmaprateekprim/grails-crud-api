#!/bin/bash

echo "🚀 Quick Deployment Script"
echo "=========================="

# Check if JAR exists
JAR_FILE="build/libs/grails-crud-api-0.1.jar"

if [ ! -f "$JAR_FILE" ]; then
    echo "📦 JAR not found. Building..."
    ./build-jar.sh
fi

echo ""
echo "📋 Deployment Options:"
echo "====================="
echo "1. Run locally (development)"
echo "2. Run with production profile"
echo "3. Run on custom port"
echo "4. Run as background service"
echo "5. Show deployment commands only"

read -p "Choose option (1-5): " choice

case $choice in
    1)
        echo "🚀 Starting application locally..."
        java -jar $JAR_FILE
        ;;
    2)
        echo "🚀 Starting with production profile..."
        java -jar $JAR_FILE --spring.profiles.active=prod
        ;;
    3)
        read -p "Enter port number: " port
        echo "🚀 Starting on port $port..."
        java -jar $JAR_FILE --server.port=$port
        ;;
    4)
        echo "🚀 Starting as background service..."
        nohup java -jar $JAR_FILE --spring.profiles.active=prod > app.log 2>&1 &
        echo "✅ Application started in background"
        echo "📝 Check logs: tail -f app.log"
        echo "🔍 Check process: ps aux | grep grails-crud-api"
        ;;
    5)
        echo ""
        echo "📋 Deployment Commands:"
        echo "======================"
        echo ""
        echo "🏗️  Build JAR:"
        echo "  ./gradlew clean bootJar"
        echo ""
        echo "📦 Copy to server:"
        echo "  scp $JAR_FILE user@server:/opt/grails-crud-api/"
        echo ""
        echo "🚀 Run commands:"
        echo "  # Development mode:"
        echo "  java -jar grails-crud-api-0.1.jar"
        echo ""
        echo "  # Production mode:"
        echo "  java -jar grails-crud-api-0.1.jar --spring.profiles.active=prod"
        echo ""
        echo "  # Custom port:"
        echo "  java -jar grails-crud-api-0.1.jar --server.port=9090"
        echo ""
        echo "  # Background service:"
        echo "  nohup java -jar grails-crud-api-0.1.jar --spring.profiles.active=prod > app.log 2>&1 &"
        echo ""
        echo "🔍 Health check:"
        echo "  curl http://localhost:8080/actuator/health"
        echo "  curl http://localhost:8080/api/products"
        ;;
    *)
        echo "❌ Invalid option"
        exit 1
        ;;
esac
