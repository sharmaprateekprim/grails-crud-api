# Quick Start Guide

## Option 1: Fixed Gradle Approach (Recommended)

```bash
cd /Users/prateeksharma/grails-crud-api
./run.sh
```

## Option 2: Use Grails Command

```bash
./start-grails.sh
```

## Option 3: Manual Steps

### Step 1: Check Gradle Wrapper
```bash
# If gradlew doesn't work, regenerate it
gradle wrapper --gradle-version 7.6.4
chmod +x gradlew
```

### Step 2: Build and Run
```bash
# Clean and build
./gradlew clean build

# Run the application
./gradlew bootRun
```

### Step 3: Alternative - Use JAR
```bash
# Build JAR
./gradlew build -x test

# Run JAR directly
java -jar build/libs/*.jar
```

## Option 4: Create Fresh Project

If all else fails, create a new Grails project:

```bash
# Install Grails via SDKMAN
curl -s "https://get.sdkman.io" | bash
source ~/.sdkman/bin/sdkman-init.sh
sdk install grails

# Create new project
grails create-app product-api --profile=rest-api
cd product-api

# Copy the source files from the existing project
# Then run:
grails run-app
```

## Troubleshooting

### Error: "Could not find or load main class bootRun"
- This means Gradle wrapper is corrupted
- Solution: Run `gradle wrapper --gradle-version 7.6.4`

### Error: "Grails not found"
- Install Grails via SDKMAN as shown above

### Error: "Java not found"
- Install Java 11 or higher
- Set JAVA_HOME environment variable

## Test the API

Once running (usually on port 8080):

```bash
# Get all products
curl http://localhost:8080/api/products

# Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Product","description":"Test description","price":29.99,"quantity":10,"category":"ELECTRONICS"}'
```

## Database Access

- H2 Console: http://localhost:8080/dbconsole
- JDBC URL: `jdbc:h2:mem:devDb`
- Username: `sa`
- Password: (empty)
