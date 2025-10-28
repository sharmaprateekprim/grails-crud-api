#!/bin/bash

echo "🧪 Running All Tests for CRUD API"
echo "================================="

cd /Users/prateeksharma/grails-crud-api

echo "📋 Checking Java version..."
java -version

echo ""
echo "🔧 Building project..."
./gradlew clean compileGroovy compileTestGroovy

echo ""
echo "🧪 Running All Tests..."
./gradlew test --continue

echo ""
echo "📊 Test Results Summary:"
echo "========================"

# Check test results
if [ -d "build/test-results/test" ]; then
    TOTAL_TESTS=$(find build/test-results/test -name "TEST-*.xml" | wc -l)
    echo "✅ Total Test Classes: $TOTAL_TESTS"
    
    echo ""
    echo "📝 Test Classes Executed:"
    find build/test-results/test -name "TEST-*.xml" | sed 's/.*TEST-/  ✓ /' | sed 's/.xml//'
else
    echo "❌ No test results found"
fi

echo ""
echo "📁 Test Reports Available:"
echo "  All Tests: build/reports/tests/test/index.html"

echo ""
echo "🚀 All tests completed!"

# Optional: Open test report
if command -v open &> /dev/null && [ -f "build/reports/tests/test/index.html" ]; then
    echo "📖 Opening test report..."
    open build/reports/tests/test/index.html
fi
