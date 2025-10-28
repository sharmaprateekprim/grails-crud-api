package com.example

import spock.lang.Specification
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

class ProductServiceSpec extends Specification {
    
    ProductService productService
    ProductRepository productRepository = Mock()
    
    def setup() {
        productService = new ProductService()
        productService.productRepository = productRepository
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
        def result = productService.getAllProducts(0, 10)
        
        then: "paginated results should be returned"
        result.products.size() == 2
        result.totalCount == 2
        result.page == 1
        result.size == 10
    }
    
    def "test getProduct with existing product"() {
        given: "an existing product"
        def product = new Product(id: 1, name: "Test Product", description: "Test description", price: 19.99, quantity: 5, category: "BOOKS")
        productRepository.findById(1L) >> Optional.of(product)
        
        when: "getProduct is called"
        def result = productService.getProduct(1L)
        
        then: "product should be returned"
        result.present
        result.get().id == 1
        result.get().name == "Test Product"
    }
    
    def "test getProduct with non-existing product"() {
        given: "repository returns empty"
        productRepository.findById(999L) >> Optional.empty()
        
        when: "getProduct is called"
        def result = productService.getProduct(999L)
        
        then: "empty optional should be returned"
        !result.present
    }
    
    def "test createProduct"() {
        given: "valid product data"
        def product = new Product(name: "Test Product", description: "Test description", price: 19.99, quantity: 5, category: "BOOKS")
        def savedProduct = new Product(id: 1, name: "Test Product", description: "Test description", price: 19.99, quantity: 5, category: "BOOKS")
        productRepository.save(product) >> savedProduct
        
        when: "createProduct is called"
        def result = productService.createProduct(product)
        
        then: "product should be created"
        result.id == 1
        result.name == "Test Product"
    }
    
    def "test updateProduct with existing product"() {
        given: "an existing product and update data"
        def existingProduct = new Product(id: 1, name: "Original", description: "Original description", price: 19.99, quantity: 5, category: "BOOKS")
        def updateData = new Product(name: "Updated", description: "Updated description", price: 29.99, quantity: 10, category: "ELECTRONICS")
        def updatedProduct = new Product(id: 1, name: "Updated", description: "Updated description", price: 29.99, quantity: 10, category: "ELECTRONICS")
        
        productRepository.findById(1L) >> Optional.of(existingProduct)
        productRepository.save(_ as Product) >> updatedProduct
        
        when: "updateProduct is called"
        def result = productService.updateProduct(1L, updateData)
        
        then: "product should be updated"
        result.present
        result.get().name == "Updated"
        result.get().price == 29.99
    }
    
    def "test deleteProduct with existing product"() {
        given: "product exists"
        productRepository.existsById(1L) >> true
        
        when: "deleteProduct is called"
        def result = productService.deleteProduct(1L)
        
        then: "product should be deleted"
        result == true
        1 * productRepository.deleteById(1L)
    }
    
    def "test searchProducts"() {
        given: "search results"
        def products = [
            new Product(id: 1, name: "iPhone", description: "Apple smartphone", price: 999.0, quantity: 10, category: "ELECTRONICS")
        ]
        productRepository.searchByNameOrDescription("iPhone") >> products
        
        when: "searchProducts is called"
        def result = productService.searchProducts("iPhone")
        
        then: "search results should be returned"
        result.size() == 1
        result[0].name == "iPhone"
    }
}
