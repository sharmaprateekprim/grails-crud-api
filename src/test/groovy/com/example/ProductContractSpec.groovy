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
    "spring.datasource.url=jdbc:h2:mem:contractdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
])
@Transactional
class ProductContractSpec extends Specification {
    
    @Autowired
    WebApplicationContext webApplicationContext
    
    @Autowired
    ProductRepository productRepository
    
    MockMvc mockMvc
    ObjectMapper objectMapper = new ObjectMapper()
    
    def setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
        setupTestData()
    }
    
    def "contract: should return list of products"() {
        when: "GET request to /api/products"
        def result = mockMvc.perform(get("/api/products"))
        
        then: "should return products list with correct structure"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.products').isArray())
            .andExpect(jsonPath('$.products[0].id').exists())
            .andExpect(jsonPath('$.products[0].name').exists())
            .andExpect(jsonPath('$.products[0].description').exists())
            .andExpect(jsonPath('$.products[0].price').exists())
            .andExpect(jsonPath('$.products[0].quantity').exists())
            .andExpect(jsonPath('$.products[0].category').exists())
            .andExpect(jsonPath('$.products[0].active').exists())
            .andExpect(jsonPath('$.totalCount').exists())
            .andExpect(jsonPath('$.page').value(1))
            .andExpect(jsonPath('$.size').value(10))
    }
    
    def "contract: should create a new product"() {
        given: "valid product data"
        def productData = [
            name: "Contract Test Product New",
            description: "This is a test product for contract testing",
            price: 29.99,
            quantity: 10,
            category: "ELECTRONICS",
            active: true
        ]
        
        when: "POST request to create product"
        def result = mockMvc.perform(post("/api/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(productData)))
        
        then: "should create product with correct structure"
        result.andExpect(status().isCreated())
            .andExpect(jsonPath('$.id').exists())
            .andExpect(jsonPath('$.name').value("Contract Test Product New"))
            .andExpect(jsonPath('$.description').value("This is a test product for contract testing"))
            .andExpect(jsonPath('$.price').value(29.99))
            .andExpect(jsonPath('$.quantity').value(10))
            .andExpect(jsonPath('$.category').value("ELECTRONICS"))
            .andExpect(jsonPath('$.active').value(true))
            .andExpect(jsonPath('$.dateCreated').exists())
            .andExpect(jsonPath('$.lastUpdated').exists())
    }
    
    def "contract: should return product by id"() {
        given: "an existing product"
        def product = createTestProduct("Contract Product", "Contract description", 19.99, 5, "BOOKS")
        
        when: "GET request to /api/products/{id}"
        def result = mockMvc.perform(get("/api/products/${product.id}"))
        
        then: "should return product with correct structure"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.id').value(product.id.intValue()))
            .andExpect(jsonPath('$.name').value("Contract Product"))
            .andExpect(jsonPath('$.description').value("Contract description"))
            .andExpect(jsonPath('$.price').value(19.99))
            .andExpect(jsonPath('$.quantity').value(5))
            .andExpect(jsonPath('$.category').value("BOOKS"))
            .andExpect(jsonPath('$.active').value(true))
            .andExpect(jsonPath('$.dateCreated').exists())
            .andExpect(jsonPath('$.lastUpdated').exists())
    }
    
    def "contract: should return validation errors for invalid product"() {
        given: "invalid product data"
        def invalidData = [
            name: "",
            description: "Short",
            price: -10.0,
            quantity: -5,
            category: "INVALID"
        ]
        
        when: "POST request with invalid data"
        def result = mockMvc.perform(post("/api/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidData)))
        
        then: "should return validation errors"
        result.andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath('$.message').value("Validation failed"))
            .andExpect(jsonPath('$.errors').isArray())
    }
    
    def "contract: should return 404 for non-existing product"() {
        when: "GET request for non-existing product"
        def result = mockMvc.perform(get("/api/products/999999"))
        
        then: "should return 404 error"
        result.andExpect(status().isNotFound())
            .andExpect(jsonPath('$.error').exists())
    }
    
    private void setupTestData() {
        productRepository.deleteAll()
        
        def testProducts = [
            new Product(
                name: "Test Product Contract 1",
                description: "This is a test product for contract testing",
                price: 29.99,
                quantity: 10,
                category: "ELECTRONICS",
                active: true
            ),
            new Product(
                name: "Test Product Contract 2", 
                description: "Another test product for contract verification",
                price: 19.99,
                quantity: 25,
                category: "BOOKS",
                active: true
            )
        ]
        
        productRepository.saveAll(testProducts)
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
