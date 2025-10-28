package com.example

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class ProductService {
    
    @Autowired
    ProductRepository productRepository
    
    def getAllProducts(int page, int size) {
        def pageable = PageRequest.of(page, Math.min(size, 100))
        def productPage = productRepository.findAll(pageable)
        
        return [
            products: productPage.content,
            totalCount: productPage.totalElements,
            page: page + 1,
            size: size
        ]
    }
    
    def getProduct(Long id) {
        return productRepository.findById(id)
    }
    
    def createProduct(Product product) {
        return productRepository.save(product)
    }
    
    def updateProduct(Long id, Product productDetails) {
        def product = productRepository.findById(id)
        
        if (!product.isPresent()) {
            return Optional.empty()
        }
        
        def existingProduct = product.get()
        existingProduct.name = productDetails.name
        existingProduct.description = productDetails.description
        existingProduct.price = productDetails.price
        existingProduct.quantity = productDetails.quantity
        existingProduct.category = productDetails.category
        existingProduct.active = productDetails.active
        
        def updatedProduct = productRepository.save(existingProduct)
        return Optional.of(updatedProduct)
    }
    
    def deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            return false
        }
        
        productRepository.deleteById(id)
        return true
    }
    
    def searchProducts(String query) {
        return productRepository.searchByNameOrDescription(query)
    }
}
