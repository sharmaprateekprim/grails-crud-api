#!/bin/bash

echo "🚀 Final Solution - Grails CRUD API"
echo "==================================="

echo "❌ Current setup has Java 8, but modern Grails needs Java 11+"
echo "📋 Your Java version:"
java -version

echo ""
echo "✅ SOLUTION OPTIONS:"
echo ""

echo "1️⃣  UPGRADE JAVA (Recommended):"
echo "   brew install openjdk@11"
echo "   export JAVA_HOME=/usr/local/opt/openjdk@11"
echo "   Then run: ./gradlew bootRun"
echo ""

echo "2️⃣  USE GRAILS COMMAND (If you have Grails installed):"
echo "   grails run-app"
echo ""

echo "3️⃣  CREATE FRESH PROJECT WITH CORRECT JAVA:"
echo "   # Install Java 11+"
echo "   # Install Grails via SDKMAN:"
echo "   curl -s 'https://get.sdkman.io' | bash"
echo "   sdk install grails"
echo "   grails create-app product-api --profile=rest-api"
echo ""

echo "4️⃣  QUICK TEST - Simple JAR approach:"
echo "   # If you have Maven installed:"
echo "   # Create a simple Spring Boot app instead"
echo ""

echo "🔍 CHECKING WHAT'S AVAILABLE:"

# Check if Grails is available
if command -v grails &> /dev/null; then
    echo "✅ Grails command found:"
    grails -version
    echo ""
    echo "🚀 STARTING WITH GRAILS COMMAND..."
    grails run-app
else
    echo "❌ Grails command not found"
fi

# Check if we can upgrade Java
if command -v brew &> /dev/null; then
    echo "✅ Homebrew found - you can upgrade Java with:"
    echo "   brew install openjdk@11"
else
    echo "❌ Homebrew not found"
fi

echo ""
echo "📝 MANUAL STEPS TO FIX:"
echo "1. Install Java 11+: brew install openjdk@11"
echo "2. Set JAVA_HOME: export JAVA_HOME=/usr/local/opt/openjdk@11"
echo "3. Run: ./gradlew bootRun"
