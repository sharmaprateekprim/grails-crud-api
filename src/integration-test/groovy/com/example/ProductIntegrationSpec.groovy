package com.example

import grails.testing.mixin.integration.Integration
import grails.gorm.transactions.Rollback
import grails.plugins.rest.client.RestBuilder
import spock.lang.Specification
import spock.lang.Shared

@Integration
@Rollback
class ProductIntegrationSpec extends Specification {
    
    @Shared
    RestBuilder rest = new RestBuilder()
    
    @Shared
    String baseUrl = "http://localhost:${serverPort}/api/products"
    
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
        def response = rest.post("${baseUrl}") {
            contentType "application/json"
            json productData
        }
        
        then: "product should be created"
        response.status == 201
        response.json.name == "Integration Test Product"
        response.json.description == "This is a test product for integration testing"
        response.json.price == 49.99
        response.json.quantity == 20
        response.json.category == "ELECTRONICS"
        response.json.active == true
        response.json.id != null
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
        def response = rest.post("${baseUrl}") {
            contentType "application/json"
            json productData
        }
        
        then: "validation error should be returned"
        response.status == 422
        response.json.message == "Validation failed"
        response.json.errors.size() > 0
    }
    
    def "test get all products"() {
        given: "existing products"
        createTestProduct("Product 1", "Description 1", 10.0, 5, "BOOKS")
        createTestProduct("Product 2", "Description 2", 20.0, 10, "ELECTRONICS")
        
        when: "GET request is made"
        def response = rest.get("${baseUrl}")
        
        then: "products should be returned"
        response.status == 200
        response.json.products.size() >= 2
        response.json.totalCount >= 2
        response.json.page == 1
        response.json.size == 10
    }
    
    def "test get product by id"() {
        given: "an existing product"
        def product = createTestProduct("Test Product", "Test description", 19.99, 5, "BOOKS")
        
        when: "GET request is made with product id"
        def response = rest.get("${baseUrl}/${product.id}")
        
        then: "product should be returned"
        response.status == 200
        response.json.id == product.id
        response.json.name == "Test Product"
        response.json.description == "Test description"
        response.json.price == 19.99
        response.json.quantity == 5
        response.json.category == "BOOKS"
    }
    
    def "test get non-existing product"() {
        when: "GET request is made with invalid id"
        def response = rest.get("${baseUrl}/999999")
        
        then: "404 should be returned"
        response.status == 404
        response.text.contains("Product not found")
    }
    
    def "test update product via PUT"() {
        given: "an existing product"
        def product = createTestProduct("Original Product", "Original description", 19.99, 5, "BOOKS")
        
        and: "update data"
        def updateData = [
            name: "Updated Product",
            price: 29.99,
            quantity: 15
        ]
        
        when: "PUT request is made"
        def response = rest.put("${baseUrl}/${product.id}") {
            contentType "application/json"
            json updateData
        }
        
        then: "product should be updated"
        response.status == 200
        response.json.name == "Updated Product"
        response.json.price == 29.99
        response.json.quantity == 15
        response.json.description == "Original description" // unchanged
        response.json.category == "BOOKS" // unchanged
    }
    
    def "test update non-existing product"() {
        given: "update data"
        def updateData = [name: "Updated Product"]
        
        when: "PUT request is made with invalid id"
        def response = rest.put("${baseUrl}/999999") {
            contentType "application/json"
            json updateData
        }
        
        then: "404 should be returned"
        response.status == 404
        response.text.contains("Product not found")
    }
    
    def "test update product with validation errors"() {
        given: "an existing product"
        def product = createTestProduct("Test Product", "Test description", 19.99, 5, "BOOKS")
        
        and: "invalid update data"
        def updateData = [
            name: "",
            price: -10.0,
            category: "INVALID_CATEGORY"
        ]
        
        when: "PUT request is made"
        def response = rest.put("${baseUrl}/${product.id}") {
            contentType "application/json"
            json updateData
        }
        
        then: "validation error should be returned"
        response.status == 422
        response.json.message == "Validation failed"
        response.json.errors.size() > 0
    }
    
    def "test delete product via DELETE"() {
        given: "an existing product"
        def product = createTestProduct("Product to Delete", "Description", 19.99, 5, "BOOKS")
        
        when: "DELETE request is made"
        def response = rest.delete("${baseUrl}/${product.id}")
        
        then: "product should be deleted"
        response.status == 204
        
        and: "product should no longer exist"
        def getResponse = rest.get("${baseUrl}/${product.id}")
        getResponse.status == 404
    }
    
    def "test delete non-existing product"() {
        when: "DELETE request is made with invalid id"
        def response = rest.delete("${baseUrl}/999999")
        
        then: "404 should be returned"
        response.status == 404
        response.text.contains("Product not found")
    }
    
    def "test pagination"() {
        given: "multiple products"
        (1..15).each { i ->
            createTestProduct("Product ${i}", "Description ${i}", 10.0 + i, 5, "BOOKS")
        }
        
        when: "GET request with pagination parameters"
        def response = rest.get("${baseUrl}?max=5&offset=5")
        
        then: "paginated results should be returned"
        response.status == 200
        response.json.products.size() == 5
        response.json.totalCount >= 15
        response.json.page == 2
        response.json.size == 5
    }
    
    def "test search products"() {
        given: "products with searchable content"
        createTestProduct("iPhone 15", "Latest Apple smartphone", 999.0, 10, "ELECTRONICS")
        createTestProduct("Samsung Galaxy", "Android smartphone", 799.0, 15, "ELECTRONICS")
        createTestProduct("MacBook Pro", "Apple laptop computer", 1999.0, 5, "ELECTRONICS")
        
        when: "search request is made"
        def response = rest.get("${baseUrl}/search?q=Apple")
        
        then: "matching products should be returned"
        response.status == 200
        response.json.size() >= 2
        response.json.every { it.name.contains("iPhone") || it.description.contains("Apple") || it.name.contains("MacBook") }
    }
    
    def "test name uniqueness constraint"() {
        given: "an existing product"
        createTestProduct("Unique Product Name", "First description", 19.99, 5, "BOOKS")
        
        and: "new product with same name"
        def productData = [
            name: "Unique Product Name",
            description: "Second description",
            price: 29.99,
            quantity: 10,
            category: "ELECTRONICS"
        ]
        
        when: "POST request is made"
        def response = rest.post("${baseUrl}") {
            contentType "application/json"
            json productData
        }
        
        then: "validation error should be returned"
        response.status == 422
        response.json.message == "Validation failed"
        response.json.errors.any { it.field == "name" }
    }
    
    private Product createTestProduct(String name, String description, BigDecimal price, Integer quantity, String category) {
        return new Product(
            name: name,
            description: description,
            price: price,
            quantity: quantity,
            category: category,
            active: true
        ).save(flush: true, failOnError: true)
    }
}
