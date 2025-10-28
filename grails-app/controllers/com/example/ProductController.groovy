package com.example

import grails.converters.JSON
import grails.validation.ValidationException
import static org.springframework.http.HttpStatus.*

class ProductController {
    
    ProductService productService
    
    static responseFormats = ['json']
    static allowedMethods = [save: "POST", update: "PUT", delete: "DELETE"]
    
    def index(Integer max) {
        params.max = Math.min(max ?: 10, 100)
        
        try {
            def products = productService.list(params)
            def totalCount = productService.count()
            
            render([
                products: products,
                totalCount: totalCount,
                page: params.offset ? (params.offset as Integer) / (params.max as Integer) + 1 : 1,
                size: params.max
            ] as JSON)
        } catch (Exception e) {
            render status: INTERNAL_SERVER_ERROR, text: "Error retrieving products: ${e.message}"
        }
    }
    
    def show(Long id) {
        if (!id) {
            render status: BAD_REQUEST, text: "Product ID is required"
            return
        }
        
        try {
            def product = productService.get(id)
            if (!product) {
                render status: NOT_FOUND, text: "Product not found with ID: ${id}"
                return
            }
            
            render product as JSON
        } catch (Exception e) {
            render status: INTERNAL_SERVER_ERROR, text: "Error retrieving product: ${e.message}"
        }
    }
    
    def save() {
        try {
            def product = productService.save(request.JSON)
            render status: CREATED, text: product as JSON
        } catch (ValidationException e) {
            render status: UNPROCESSABLE_ENTITY, text: [
                message: "Validation failed",
                errors: e.errors.allErrors.collect { 
                    [field: it.field, message: it.defaultMessage] 
                }
            ] as JSON
        } catch (Exception e) {
            render status: INTERNAL_SERVER_ERROR, text: "Error creating product: ${e.message}"
        }
    }
    
    def update(Long id) {
        if (!id) {
            render status: BAD_REQUEST, text: "Product ID is required"
            return
        }
        
        try {
            def product = productService.update(id, request.JSON)
            if (!product) {
                render status: NOT_FOUND, text: "Product not found with ID: ${id}"
                return
            }
            
            render product as JSON
        } catch (ValidationException e) {
            render status: UNPROCESSABLE_ENTITY, text: [
                message: "Validation failed",
                errors: e.errors.allErrors.collect { 
                    [field: it.field, message: it.defaultMessage] 
                }
            ] as JSON
        } catch (Exception e) {
            render status: INTERNAL_SERVER_ERROR, text: "Error updating product: ${e.message}"
        }
    }
    
    def delete(Long id) {
        if (!id) {
            render status: BAD_REQUEST, text: "Product ID is required"
            return
        }
        
        try {
            def deleted = productService.delete(id)
            if (!deleted) {
                render status: NOT_FOUND, text: "Product not found with ID: ${id}"
                return
            }
            
            render status: NO_CONTENT
        } catch (Exception e) {
            render status: INTERNAL_SERVER_ERROR, text: "Error deleting product: ${e.message}"
        }
    }
    
    def search() {
        def query = params.q
        if (!query) {
            render status: BAD_REQUEST, text: "Search query 'q' parameter is required"
            return
        }
        
        try {
            def products = productService.search(query)
            render products as JSON
        } catch (Exception e) {
            render status: INTERNAL_SERVER_ERROR, text: "Error searching products: ${e.message}"
        }
    }
}
