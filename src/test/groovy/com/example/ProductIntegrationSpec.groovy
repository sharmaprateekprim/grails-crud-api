package com.example

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext
import spock.lang.Specification

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = [
    "spring.datasource.url=jdbc:h2:mem:integrationdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
])
@Transactional
class ProductIntegrationSpec extends Specification {
    
    @Autowired
    WebApplicationContext webApplicationContext
    
    @Autowired
    ProductRepository productRepository
    
    MockMvc mockMvc
    ObjectMapper objectMapper = new ObjectMapper()
    
    def setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
        productRepository.deleteAll() // Clear data before each test
    }
    
    def "test create product via POST"() {
        given: "product data"
        def productData = [
            name: "Integration Test Product",
            description: "This is a test product for integration testing",
            price: 49.99,
            quantity: 20,
            category: "ELECTRONICS",
            active: true
        ]
        
        when: "POST request is made"
        def result = mockMvc.perform(post("/api/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(productData)))
        
        then: "product should be created"
        result.andExpect(status().isCreated())
            .andExpect(jsonPath('$.name').value("Integration Test Product"))
            .andExpect(jsonPath('$.description').value("This is a test product for integration testing"))
            .andExpect(jsonPath('$.price').value(49.99))
            .andExpect(jsonPath('$.quantity').value(20))
            .andExpect(jsonPath('$.category').value("ELECTRONICS"))
            .andExpect(jsonPath('$.active').value(true))
            .andExpect(jsonPath('$.id').exists())
    }
    
    def "test create product with validation errors"() {
        given: "invalid product data"
        def productData = [
            name: "",
            description: "Short",
            price: -10.0,
            quantity: -5,
            category: "INVALID_CATEGORY"
        ]
        
        when: "POST request is made"
        def result = mockMvc.perform(post("/api/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(productData)))
        
        then: "validation error should be returned"
        result.andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath('$.message').value("Validation failed"))
            .andExpect(jsonPath('$.errors').isArray())
    }
    
    def "test get all products"() {
        given: "existing products"
        createTestProduct("Integration Product 1", "Description 1", 10.0, 5, "BOOKS")
        createTestProduct("Integration Product 2", "Description 2", 20.0, 10, "ELECTRONICS")
        
        when: "GET request is made"
        def result = mockMvc.perform(get("/api/products"))
        
        then: "products should be returned"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.products').isArray())
            .andExpect(jsonPath('$.products.length()').value(2))
            .andExpect(jsonPath('$.totalCount').value(2))
            .andExpect(jsonPath('$.page').value(1))
            .andExpect(jsonPath('$.size').value(10))
    }
    
    def "test get product by id"() {
        given: "an existing product"
        def product = createTestProduct("Test Product", "Test description", 19.99, 5, "BOOKS")
        
        when: "GET request is made with product id"
        def result = mockMvc.perform(get("/api/products/${product.id}"))
        
        then: "product should be returned"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.id').value(product.id))
            .andExpect(jsonPath('$.name').value("Test Product"))
            .andExpect(jsonPath('$.description').value("Test description"))
            .andExpect(jsonPath('$.price').value(19.99))
            .andExpect(jsonPath('$.quantity').value(5))
            .andExpect(jsonPath('$.category').value("BOOKS"))
    }
    
    def "test get non-existing product"() {
        when: "GET request is made with invalid id"
        def result = mockMvc.perform(get("/api/products/999999"))
        
        then: "404 should be returned"
        result.andExpect(status().isNotFound())
            .andExpect(jsonPath('$.error').exists())
    }
    
    def "test update product via PUT"() {
        given: "an existing product"
        def product = createTestProduct("Original Product", "Original description", 19.99, 5, "BOOKS")
        
        and: "update data"
        def updateData = [
            name: "Updated Product",
            description: "Updated description",
            price: 29.99,
            quantity: 15,
            category: "ELECTRONICS",
            active: true
        ]
        
        when: "PUT request is made"
        def result = mockMvc.perform(put("/api/products/${product.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updateData)))
        
        then: "product should be updated"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.name').value("Updated Product"))
            .andExpect(jsonPath('$.description').value("Updated description"))
            .andExpect(jsonPath('$.price').value(29.99))
            .andExpect(jsonPath('$.quantity').value(15))
            .andExpect(jsonPath('$.category').value("ELECTRONICS"))
    }
    
    def "test delete product via DELETE"() {
        given: "an existing product"
        def product = createTestProduct("Product to Delete", "Description", 19.99, 5, "BOOKS")
        
        when: "DELETE request is made"
        def result = mockMvc.perform(delete("/api/products/${product.id}"))
        
        then: "product should be deleted"
        result.andExpect(status().isNoContent())
        
        and: "product should no longer exist"
        !productRepository.existsById(product.id)
    }
    
    def "test search products"() {
        given: "products with searchable content"
        createTestProduct("iPhone 15 Integration", "Latest Apple smartphone", 999.0, 10, "ELECTRONICS")
        createTestProduct("Samsung Galaxy Integration", "Android smartphone", 799.0, 15, "ELECTRONICS")
        createTestProduct("MacBook Pro Integration", "Apple laptop computer", 1999.0, 5, "ELECTRONICS")
        
        when: "search request is made"
        def result = mockMvc.perform(get("/api/products/search?q=Apple"))
        
        then: "matching products should be returned"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$').isArray())
            .andExpect(jsonPath('$.length()').value(2))
    }
    
    def "test pagination"() {
        given: "multiple products"
        (1..15).each { i ->
            createTestProduct("Integration Product ${i}", "Description ${i}", 10.0 + i, 5, "BOOKS")
        }
        
        when: "GET request with pagination parameters"
        def result = mockMvc.perform(get("/api/products?page=1&size=5"))
        
        then: "paginated results should be returned"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.products.length()').value(5))
            .andExpect(jsonPath('$.totalCount').value(15))
            .andExpect(jsonPath('$.page').value(2))
            .andExpect(jsonPath('$.size').value(5))
    }
    
    private Product createTestProduct(String name, String description, BigDecimal price, Integer quantity, String category) {
        def product = new Product(
            name: name,
            description: description,
            price: price,
            quantity: quantity,
            category: category,
            active: true
        )
        return productRepository.save(product)
    }
}
