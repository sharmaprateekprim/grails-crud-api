# Test Commands for CRUD API

## Run All Tests
```bash
./run-tests.sh
```

## Individual Test Types

### Unit Tests Only
```bash
./gradlew test --tests "*Spec" --exclude-task contractTest
```

### Integration Tests Only  
```bash
./gradlew test --tests "*IntegrationSpec"
```

### Contract Tests Only
```bash
./gradlew contractTest
```

### Specific Test Classes
```bash
# Product domain tests
./gradlew test --tests "ProductSpec"

# Controller tests
./gradlew test --tests "ProductControllerSpec"

# Repository tests
./gradlew test --tests "ProductRepositorySpec"

# Integration tests
./gradlew test --tests "ProductIntegrationSpec"
```

### Test with Coverage
```bash
./gradlew test jacocoTestReport
```

### Clean and Test
```bash
./gradlew clean test
```

## Test Reports

After running tests, reports are available at:
- **Unit Tests**: `build/reports/tests/test/index.html`
- **Contract Tests**: `build/reports/tests/contractTest/index.html`
- **Coverage**: `build/reports/jacoco/test/html/index.html`

## Test Categories

### Unit Tests (`*Spec.groovy`)
- **ProductSpec**: Domain model validation tests
- **ProductControllerSpec**: Controller logic tests with mocked dependencies
- **ProductRepositorySpec**: Repository query tests with test database

### Integration Tests (`*IntegrationSpec.groovy`)
- **ProductIntegrationSpec**: Full HTTP request/response tests with real database

### Contract Tests (`contracts/*.groovy`)
- **get_products.groovy**: Contract for GET /api/products
- **create_product.groovy**: Contract for POST /api/products
- **get_product_by_id.groovy**: Contract for GET /api/products/{id}

## Sample Test Execution

```bash
# Quick test run
./gradlew test --continue

# Verbose test output
./gradlew test --info

# Test specific package
./gradlew test --tests "com.example.*"

# Test with system properties
./gradlew test -Dspring.profiles.active=test
```
