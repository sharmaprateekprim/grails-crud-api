package com.example

class BootStrap {

    def init = { servletContext ->
        // Create sample products for testing
        if (Product.count() == 0) {
            log.info "Creating sample products..."
            
            new Product(
                name: "iPhone 15",
                description: "Latest Apple smartphone with advanced features",
                price: 999.99,
                quantity: 50,
                category: "ELECTRONICS",
                active: true
            ).save(failOnError: true)
            
            new Product(
                name: "Nike Air Max",
                description: "Comfortable running shoes for athletes",
                price: 129.99,
                quantity: 25,
                category: "SPORTS",
                active: true
            ).save(failOnError: true)
            
            new Product(
                name: "The Great Gatsby",
                description: "Classic American novel by F. Scott Fitzgerald",
                price: 12.99,
                quantity: 100,
                category: "BOOKS",
                active: true
            ).save(failOnError: true)
            
            new Product(
                name: "Coffee Maker",
                description: "Automatic drip coffee maker with timer",
                price: 79.99,
                quantity: 15,
                category: "HOME",
                active: false
            ).save(failOnError: true)
            
            log.info "Created ${Product.count()} sample products"
        }
    }
    
    def destroy = {
        // Cleanup code if needed
    }
}
