package com.example

import spock.lang.Specification
import javax.validation.ConstraintViolation
import javax.validation.Validation
import javax.validation.Validator

class ProductSpec extends Specification {
    
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator()
    
    def "test valid product creation"() {
        given: "a valid product"
        def product = new Product(
            name: "Test Product",
            description: "This is a test product description",
            price: 29.99,
            quantity: 10,
            category: "ELECTRONICS",
            active: true
        )
        
        when: "the product is validated"
        Set<ConstraintViolation<Product>> violations = validator.validate(product)
        
        then: "validation should pass"
        violations.isEmpty()
    }
    
    def "test product validation constraints"() {
        given: "a product with invalid data"
        def product = new Product(
            name: name,
            description: description,
            price: price,
            quantity: quantity,
            category: category,
            active: active
        )
        
        when: "the product is validated"
        Set<ConstraintViolation<Product>> violations = validator.validate(product)
        
        then: "validation should fail with expected errors"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == field }
        
        where:
        name | description | price | quantity | category | active | field
        ""   | "Valid description here" | 10.0  | 5       | "BOOKS"  | true   | "name"
        "A"  | "Valid description here" | 10.0  | 5       | "BOOKS"  | true   | "name"
        "Valid Name" | "Short" | 10.0 | 5 | "BOOKS" | true | "description"
        "Valid Name" | "Valid description here" | null | 5 | "BOOKS" | true | "price"
        "Valid Name" | "Valid description here" | 0.0 | 5 | "BOOKS" | true | "price"
        "Valid Name" | "Valid description here" | 10.0 | null | "BOOKS" | true | "quantity"
        "Valid Name" | "Valid description here" | 10.0 | -1 | "BOOKS" | true | "quantity"
        "Valid Name" | "Valid description here" | 10.0 | 5 | "" | true | "category"
    }
    
    def "test category validation"() {
        given: "a product with invalid category"
        def product = new Product(
            name: "Test Product",
            description: "Valid description here",
            price: 10.0,
            quantity: 5,
            category: "INVALID_CATEGORY",
            active: true
        )
        
        when: "category validation is checked"
        def isValid = product.isCategoryValid()
        
        then: "validation should fail"
        !isValid
    }
    
    def "test valid categories"() {
        given: "a product with valid category"
        def product = new Product(
            name: "Test Product",
            description: "Valid description here",
            price: 10.0,
            quantity: 5,
            category: category,
            active: true
        )
        
        when: "category validation is checked"
        def isValid = product.isCategoryValid()
        
        then: "validation should pass"
        isValid
        
        where:
        category << ["ELECTRONICS", "CLOTHING", "BOOKS", "HOME", "SPORTS"]
    }
    
    def "test preUpdate method"() {
        given: "a product"
        def product = new Product(
            name: "Test Product",
            description: "Test description",
            price: 19.99,
            quantity: 5,
            category: "BOOKS"
        )
        def originalDate = product.lastUpdated
        
        when: "preUpdate is called"
        Thread.sleep(10) // Ensure time difference
        product.preUpdate()
        
        then: "lastUpdated should be updated"
        product.lastUpdated > originalDate
    }
}
