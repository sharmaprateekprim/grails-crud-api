#!/bin/bash

echo "🏗️  Building Deployable JAR"
echo "=========================="

cd /Users/prateeksharma/grails-crud-api

echo "📋 Project Information:"
echo "  Name: grails-crud-api"
echo "  Version: $(grep 'version' build.gradle | cut -d'"' -f2)"
echo "  Java Version: $(java -version 2>&1 | head -1)"
echo ""

echo "🧪 Running Tests..."
./gradlew test

if [ $? -ne 0 ]; then
    echo "❌ Tests failed. Fix tests before building JAR."
    exit 1
fi

echo "✅ Tests passed!"
echo ""

echo "🔨 Building JAR..."
./gradlew clean bootJar

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ JAR Build Successful!"
    echo "========================"
    
    JAR_FILE=$(find build/libs -name "*.jar" | head -1)
    JAR_SIZE=$(du -h "$JAR_FILE" | cut -f1)
    
    echo "📦 JAR Details:"
    echo "  File: $JAR_FILE"
    echo "  Size: $JAR_SIZE"
    echo "  Location: $(pwd)/$JAR_FILE"
    echo ""
    
    echo "🚀 Deployment Commands:"
    echo "======================"
    echo "# Copy JAR to target server:"
    echo "  scp $JAR_FILE user@server:/opt/grails-crud-api/"
    echo ""
    echo "# Run on target server:"
    echo "  java -jar $(basename $JAR_FILE)"
    echo ""
    echo "# Run with production profile:"
    echo "  java -jar $(basename $JAR_FILE) --spring.profiles.active=prod"
    echo ""
    echo "# Run with custom port:"
    echo "  java -jar $(basename $JAR_FILE) --server.port=9090"
    echo ""
    echo "# Run as background service:"
    echo "  nohup java -jar $(basename $JAR_FILE) > app.log 2>&1 &"
    
else
    echo "❌ JAR Build Failed!"
    exit 1
fi
