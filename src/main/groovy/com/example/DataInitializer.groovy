package com.example

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
class DataInitializer implements CommandLineRunner {
    
    @Autowired
    ProductRepository productRepository
    
    @Override
    void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            println "Creating sample products..."
            
            productRepository.saveAll([
                new Product(
                    name: "iPhone 15",
                    description: "Latest Apple smartphone with advanced features",
                    price: 999.99,
                    quantity: 50,
                    category: "ELECTRONICS",
                    active: true
                ),
                new Product(
                    name: "Nike Air Max",
                    description: "Comfortable running shoes for athletes",
                    price: 129.99,
                    quantity: 25,
                    category: "SPORTS",
                    active: true
                ),
                new Product(
                    name: "The Great Gatsby",
                    description: "Classic American novel by F. Scott Fitzgerald",
                    price: 12.99,
                    quantity: 100,
                    category: "BOOKS",
                    active: true
                ),
                new Product(
                    name: "Coffee Maker",
                    description: "Automatic drip coffee maker with timer",
                    price: 79.99,
                    quantity: 15,
                    category: "HOME",
                    active: false
                )
            ])
            
            println "Created ${productRepository.count()} sample products"
        }
    }
}
