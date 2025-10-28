package com.example

import grails.gorm.transactions.Transactional
import grails.validation.ValidationException

@Transactional
class ProductService {
    
    def list(Map params) {
        return Product.list(params)
    }
    
    def get(Long id) {
        return Product.get(id)
    }
    
    def count() {
        return Product.count()
    }
    
    def save(Map productData) {
        def product = new Product()
        product.properties = productData
        
        if (!product.save(flush: true)) {
            throw new ValidationException("Product validation failed", product.errors)
        }
        
        return product
    }
    
    def update(Long id, Map productData) {
        def product = Product.get(id)
        if (!product) {
            return null
        }
        
        product.properties = productData
        
        if (!product.save(flush: true)) {
            throw new ValidationException("Product validation failed", product.errors)
        }
        
        return product
    }
    
    def delete(Long id) {
        def product = Product.get(id)
        if (!product) {
            return false
        }
        
        product.delete(flush: true)
        return true
    }
    
    def findByCategory(String category) {
        return Product.findAllByCategory(category)
    }
    
    def findActiveProducts() {
        return Product.findAllByActive(true)
    }
    
    def search(String query) {
        return Product.findAllByNameIlikeOrDescriptionIlike("%${query}%", "%${query}%")
    }
}
