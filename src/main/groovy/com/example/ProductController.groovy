package com.example

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*
import org.springframework.web.bind.MethodArgumentNotValidException

import javax.validation.Valid

@RestController
@RequestMapping("/api/products")
class ProductController {
    
    @Autowired
    ProductRepository productRepository
    
    @GetMapping
    ResponseEntity<Map> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            def pageable = PageRequest.of(page, Math.min(size, 100))
            def productPage = productRepository.findAll(pageable)
            
            def response = [
                products: productPage.content,
                totalCount: productPage.totalElements,
                page: page + 1,
                size: size
            ]
            
            return ResponseEntity.ok(response)
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body([error: "Error retrieving products: ${e.message}"])
        }
    }
    
    @GetMapping("/{id}")
    ResponseEntity getProduct(@PathVariable Long id) {
        if (!id) {
            return ResponseEntity.badRequest().body([error: "Product ID is required"])
        }
        
        try {
            def product = productRepository.findById(id)
            return product.isPresent() ? 
                ResponseEntity.ok(product.get()) : 
                ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body([error: "Product not found with ID: ${id}"])
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body([error: "Error retrieving product: ${e.message}"])
        }
    }
    
    @PostMapping
    ResponseEntity createProduct(@Valid @RequestBody Product product) {
        try {
            def savedProduct = productRepository.save(product)
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct)
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body([error: "Error creating product: ${e.message}"])
        }
    }
    
    @PutMapping("/{id}")
    ResponseEntity updateProduct(@PathVariable Long id, @Valid @RequestBody Product productDetails) {
        if (!id) {
            return ResponseEntity.badRequest().body([error: "Product ID is required"])
        }
        
        try {
            def product = productRepository.findById(id)
            
            if (!product.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body([error: "Product not found with ID: ${id}"])
            }
            
            def existingProduct = product.get()
            existingProduct.name = productDetails.name
            existingProduct.description = productDetails.description
            existingProduct.price = productDetails.price
            existingProduct.quantity = productDetails.quantity
            existingProduct.category = productDetails.category
            existingProduct.active = productDetails.active
            
            def updatedProduct = productRepository.save(existingProduct)
            return ResponseEntity.ok(updatedProduct)
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body([error: "Error updating product: ${e.message}"])
        }
    }
    
    @DeleteMapping("/{id}")
    ResponseEntity deleteProduct(@PathVariable Long id) {
        if (!id) {
            return ResponseEntity.badRequest().body([error: "Product ID is required"])
        }
        
        try {
            if (!productRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body([error: "Product not found with ID: ${id}"])
            }
            
            productRepository.deleteById(id)
            return ResponseEntity.noContent().build()
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body([error: "Error deleting product: ${e.message}"])
        }
    }
    
    @GetMapping("/search")
    ResponseEntity searchProducts(@RequestParam String q) {
        if (!q) {
            return ResponseEntity.badRequest()
                .body([error: "Search query 'q' parameter is required"])
        }
        
        try {
            def products = productRepository.searchByNameOrDescription(q)
            return ResponseEntity.ok(products)
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body([error: "Error searching products: ${e.message}"])
        }
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity handleValidationExceptions(MethodArgumentNotValidException ex) {
        def errors = []
        ex.bindingResult.fieldErrors.each { error ->
            errors.add([
                field: error.field,
                message: error.defaultMessage
            ])
        }
        
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body([
                message: "Validation failed",
                errors: errors
            ])
    }
}
