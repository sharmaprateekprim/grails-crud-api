package com.example

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import spock.lang.Specification

@DataJpaTest
class ProductRepositorySpec extends Specification {
    
    @Autowired
    TestEntityManager entityManager
    
    @Autowired
    ProductRepository productRepository
    
    def "test findByCategory"() {
        given: "products in different categories"
        def book1 = new Product(name: "Book 1", description: "Description 1", price: 10.0, quantity: 5, category: "BOOKS", active: true)
        def book2 = new Product(name: "Book 2", description: "Description 2", price: 15.0, quantity: 3, category: "BOOKS", active: true)
        def phone = new Product(name: "Phone", description: "Description 3", price: 500.0, quantity: 2, category: "ELECTRONICS", active: true)
        
        entityManager.persistAndFlush(book1)
        entityManager.persistAndFlush(book2)
        entityManager.persistAndFlush(phone)
        
        when: "finding products by category"
        def books = productRepository.findByCategory("BOOKS")
        
        then: "only books should be returned"
        books.size() == 2
        books.every { it.category == "BOOKS" }
        books.find { it.name == "Book 1" } != null
        books.find { it.name == "Book 2" } != null
    }
    
    def "test findByActive"() {
        given: "active and inactive products"
        def activeProduct = new Product(name: "Active", description: "Description 1", price: 10.0, quantity: 5, category: "BOOKS", active: true)
        def inactiveProduct = new Product(name: "Inactive", description: "Description 2", price: 20.0, quantity: 10, category: "ELECTRONICS", active: false)
        def anotherActive = new Product(name: "Another Active", description: "Description 3", price: 30.0, quantity: 15, category: "CLOTHING", active: true)
        
        entityManager.persistAndFlush(activeProduct)
        entityManager.persistAndFlush(inactiveProduct)
        entityManager.persistAndFlush(anotherActive)
        
        when: "finding active products"
        def activeProducts = productRepository.findByActive(true)
        
        then: "only active products should be returned"
        activeProducts.size() == 2
        activeProducts.every { it.active == true }
        activeProducts.find { it.name == "Active" } != null
        activeProducts.find { it.name == "Another Active" } != null
    }
    
    def "test searchByNameOrDescription"() {
        given: "products with searchable content"
        def iphone = new Product(name: "iPhone 15", description: "Latest Apple smartphone", price: 999.0, quantity: 10, category: "ELECTRONICS", active: true)
        def macbook = new Product(name: "MacBook Pro", description: "Apple laptop computer", price: 1999.0, quantity: 5, category: "ELECTRONICS", active: true)
        def samsung = new Product(name: "Samsung Galaxy", description: "Android smartphone", price: 799.0, quantity: 15, category: "ELECTRONICS", active: true)
        
        entityManager.persistAndFlush(iphone)
        entityManager.persistAndFlush(macbook)
        entityManager.persistAndFlush(samsung)
        
        when: "searching for 'Apple'"
        def appleProducts = productRepository.searchByNameOrDescription("Apple")
        
        then: "products containing 'Apple' should be returned"
        appleProducts.size() == 2
        appleProducts.find { it.name == "iPhone 15" } != null
        appleProducts.find { it.name == "MacBook Pro" } != null
    }
    
    def "test searchByNameOrDescription case insensitive"() {
        given: "a product"
        def product = new Product(name: "iPhone", description: "Apple smartphone", price: 999.0, quantity: 10, category: "ELECTRONICS", active: true)
        entityManager.persistAndFlush(product)
        
        when: "searching with different cases"
        def results1 = productRepository.searchByNameOrDescription("iphone")
        def results2 = productRepository.searchByNameOrDescription("APPLE")
        def results3 = productRepository.searchByNameOrDescription("SmartPhone")
        
        then: "search should be case insensitive"
        results1.size() == 1
        results2.size() == 1
        results3.size() == 1
        results1[0].name == "iPhone"
        results2[0].name == "iPhone"
        results3[0].name == "iPhone"
    }
    
    def "test searchByNameOrDescription with no results"() {
        given: "a product"
        def product = new Product(name: "iPhone", description: "Apple smartphone", price: 999.0, quantity: 10, category: "ELECTRONICS", active: true)
        entityManager.persistAndFlush(product)
        
        when: "searching for non-existent term"
        def results = productRepository.searchByNameOrDescription("NonExistent")
        
        then: "no results should be returned"
        results.isEmpty()
    }
}
