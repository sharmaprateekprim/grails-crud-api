package com.example

import io.restassured.module.mockmvc.RestAssuredMockMvc
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import org.springframework.web.context.WebApplicationContext
import spock.lang.Specification

@SpringBootTest
@TestPropertySource(properties = [
    "spring.datasource.url=jdbc:h2:mem:contractdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
])
class ProductContractTestBase extends Specification {
    
    @Autowired
    WebApplicationContext webApplicationContext
    
    @Autowired
    ProductRepository productRepository
    
    def setup() {
        RestAssuredMockMvc.webAppContextSetup(webApplicationContext)
        setupTestData()
    }
    
    private void setupTestData() {
        // Clear existing data
        productRepository.deleteAll()
        
        // Create test products for contract tests
        def testProducts = [
            new Product(
                name: "Contract Test Product",
                description: "This is a test product for contract testing",
                price: 29.99,
                quantity: 10,
                category: "ELECTRONICS",
                active: true
            ),
            new Product(
                name: "iPhone 15",
                description: "Latest Apple smartphone with advanced features",
                price: 999.99,
                quantity: 50,
                category: "ELECTRONICS",
                active: true
            ),
            new Product(
                name: "Test Book",
                description: "A test book for contract verification",
                price: 19.99,
                quantity: 25,
                category: "BOOKS",
                active: true
            )
        ]
        
        productRepository.saveAll(testProducts)
    }
}
