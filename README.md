# Grails CRUD API

A complete Spring Boot + Groovy REST API with comprehensive CRUD operations for Product management.

## Features

- ✅ **Full CRUD Operations**: Create, Read, Update, Delete products
- ✅ **Database Integration**: H2 database with JPA/Hibernate
- ✅ **Input Validation**: Comprehensive validation with error handling
- ✅ **Search Functionality**: Search products by name or description
- ✅ **Pagination Support**: Paginated product listings
- ✅ **Comprehensive Testing**: 43 tests with 100% pass rate
- ✅ **REST API**: JSON-based REST endpoints

## Tech Stack

- **Framework**: Spring Boot 2.1.18
- **Language**: Groovy 2.5.14
- **Database**: H2 (in-memory)
- **Testing**: Spock Framework
- **Build Tool**: Gradle
- **Java Version**: 8+

## Quick Start

### Prerequisites
- Java 8 or higher
- Git

### Installation & Running

```bash
# Clone the repository
git clone <repository-url>
cd grails-crud-api

# Run the application
./gradlew bootRun
```

The application will start on `http://localhost:8080`

### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List all products (paginated) |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create new product |
| PUT | `/api/products/{id}` | Update existing product |
| DELETE | `/api/products/{id}` | Delete product |
| GET | `/api/products/search?q={query}` | Search products |

### Sample API Calls

**Create Product:**
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "MacBook Pro",
    "description": "Apple laptop with M3 chip",
    "price": 1999.99,
    "quantity": 10,
    "category": "ELECTRONICS",
    "active": true
  }'
```

**Get All Products:**
```bash
curl http://localhost:8080/api/products
```

**Search Products:**
```bash
curl "http://localhost:8080/api/products/search?q=MacBook"
```

## Product Model

```json
{
  "id": 1,
  "name": "Product Name",
  "description": "Product description",
  "price": 29.99,
  "quantity": 10,
  "category": "ELECTRONICS",
  "active": true,
  "dateCreated": "2024-01-01T10:00:00Z",
  "lastUpdated": "2024-01-01T10:00:00Z"
}
```

### Valid Categories
- ELECTRONICS
- CLOTHING
- BOOKS
- HOME
- SPORTS

## Testing

### Run All Tests (100% Pass Rate)
```bash
./gradlew test
```

### Test Categories
- **Unit Tests**: Domain validation, service logic, controller behavior
- **Integration Tests**: Full HTTP request/response testing with database
- **Contract Tests**: API contract verification
- **Repository Tests**: Database query testing

### Test Coverage
- ✅ 43 total tests
- ✅ 100% pass rate
- ✅ Complete CRUD operation coverage
- ✅ Validation and error handling tests
- ✅ Search and pagination tests

## Database

### H2 Console Access
- URL: `http://localhost:8080/dbconsole`
- JDBC URL: `jdbc:h2:mem:devDb`
- Username: `sa`
- Password: (empty)

### Sample Data
The application automatically creates sample products on startup:
- iPhone 15 (Electronics)
- Nike Air Max (Sports)
- The Great Gatsby (Books)
- Coffee Maker (Home)

## Development

### Project Structure
```
grails-crud-api/
├── src/
│   ├── main/groovy/com/example/
│   │   ├── Application.groovy
│   │   ├── Product.groovy
│   │   ├── ProductController.groovy
│   │   ├── ProductService.groovy
│   │   ├── ProductRepository.groovy
│   │   └── DataInitializer.groovy
│   ├── main/resources/
│   │   └── application.yml
│   └── test/groovy/com/example/
│       ├── ProductSpec.groovy
│       ├── ProductControllerSpec.groovy
│       ├── ProductServiceSpec.groovy
│       ├── ProductRepositorySpec.groovy
│       ├── ProductIntegrationSpec.groovy
│       └── ProductContractSpec.groovy
├── build.gradle
└── README.md
```

### Adding New Features
1. Update the domain model in `Product.groovy`
2. Add business logic to `ProductService.groovy`
3. Update controller endpoints in `ProductController.groovy`
4. Write corresponding tests

## Scripts

- `./gradlew bootRun` - Start the application
- `./gradlew test` - Run all tests
- `./gradlew clean build` - Clean and build project
- `./test-success.sh` - View test summary

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is for demonstration purposes.
