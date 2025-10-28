package com.example

import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import spock.lang.Specification

class ProductControllerSpec extends Specification {
    
    ProductController controller
    ProductRepository productRepository = Mock()
    
    def setup() {
        controller = new ProductController()
        controller.productRepository = productRepository
    }
    
    def "test getAllProducts returns paginated results"() {
        given: "mock products"
        def products = [
            new Product(id: 1, name: "Product 1", description: "Description 1", price: 10.0, quantity: 5, category: "BOOKS"),
            new Product(id: 2, name: "Product 2", description: "Description 2", price: 20.0, quantity: 10, category: "ELECTRONICS")
        ]
        def page = new PageImpl(products, PageRequest.of(0, 10), 2)
        productRepository.findAll(_ as PageRequest) >> page
        
        when: "getAllProducts is called"
        def response = controller.getAllProducts(0, 10)
        
        then: "response should contain paginated data"
        response.statusCode == HttpStatus.OK
        response.body.products.size() == 2
        response.body.totalCount == 2
        response.body.page == 1
        response.body.size == 10
    }
    
    def "test getProduct with existing product"() {
        given: "an existing product"
        def product = new Product(id: 1, name: "Test Product", description: "Test description", price: 19.99, quantity: 5, category: "BOOKS")
        productRepository.findById(1L) >> Optional.of(product)
        
        when: "getProduct is called"
        def response = controller.getProduct(1L)
        
        then: "product should be returned"
        response.statusCode == HttpStatus.OK
        response.body.id == 1
        response.body.name == "Test Product"
    }
    
    def "test getProduct with non-existing product"() {
        given: "repository returns empty"
        productRepository.findById(999L) >> Optional.empty()
        
        when: "getProduct is called"
        def response = controller.getProduct(999L)
        
        then: "404 should be returned"
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.error.contains("Product not found")
    }
    
    def "test getProduct with null id"() {
        when: "getProduct is called with null id"
        def response = controller.getProduct(null)
        
        then: "400 should be returned"
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.error == "Product ID is required"
    }
    
    def "test createProduct with valid data"() {
        given: "valid product data"
        def product = new Product(name: "Test Product", description: "Test description", price: 19.99, quantity: 5, category: "BOOKS")
        def savedProduct = new Product(id: 1, name: "Test Product", description: "Test description", price: 19.99, quantity: 5, category: "BOOKS")
        productRepository.save(product) >> savedProduct
        
        when: "createProduct is called"
        def response = controller.createProduct(product)
        
        then: "product should be created"
        response.statusCode == HttpStatus.CREATED
        response.body.id == 1
        response.body.name == "Test Product"
    }
    
    def "test updateProduct with existing product"() {
        given: "an existing product and update data"
        def existingProduct = new Product(id: 1, name: "Original", description: "Original description", price: 19.99, quantity: 5, category: "BOOKS")
        def updateData = new Product(name: "Updated", description: "Updated description", price: 29.99, quantity: 10, category: "ELECTRONICS")
        def updatedProduct = new Product(id: 1, name: "Updated", description: "Updated description", price: 29.99, quantity: 10, category: "ELECTRONICS")
        
        productRepository.findById(1L) >> Optional.of(existingProduct)
        productRepository.save(_ as Product) >> updatedProduct
        
        when: "updateProduct is called"
        def response = controller.updateProduct(1L, updateData)
        
        then: "product should be updated"
        response.statusCode == HttpStatus.OK
        response.body.name == "Updated"
        response.body.price == 29.99
    }
    
    def "test updateProduct with non-existing product"() {
        given: "repository returns empty"
        def updateData = new Product(name: "Updated")
        productRepository.findById(999L) >> Optional.empty()
        
        when: "updateProduct is called"
        def response = controller.updateProduct(999L, updateData)
        
        then: "404 should be returned"
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.error.contains("Product not found")
    }
    
    def "test deleteProduct with existing product"() {
        given: "product exists"
        productRepository.existsById(1L) >> true
        
        when: "deleteProduct is called"
        def response = controller.deleteProduct(1L)
        
        then: "product should be deleted"
        response.statusCode == HttpStatus.NO_CONTENT
        1 * productRepository.deleteById(1L)
    }
    
    def "test deleteProduct with non-existing product"() {
        given: "product doesn't exist"
        productRepository.existsById(999L) >> false
        
        when: "deleteProduct is called"
        def response = controller.deleteProduct(999L)
        
        then: "404 should be returned"
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.error.contains("Product not found")
    }
    
    def "test searchProducts with query"() {
        given: "search results"
        def products = [
            new Product(id: 1, name: "iPhone", description: "Apple smartphone", price: 999.0, quantity: 10, category: "ELECTRONICS")
        ]
        productRepository.searchByNameOrDescription("iPhone") >> products
        
        when: "searchProducts is called"
        def response = controller.searchProducts("iPhone")
        
        then: "search results should be returned"
        response.statusCode == HttpStatus.OK
        response.body.size() == 1
        response.body[0].name == "iPhone"
    }
    
    def "test searchProducts without query"() {
        when: "searchProducts is called without query"
        def response = controller.searchProducts(null)
        
        then: "400 should be returned"
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.error.contains("Search query 'q' parameter is required")
    }
}
