package com.example

import javax.persistence.*
import javax.validation.constraints.*

@Entity
@Table(name = "products")
class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id
    
    @NotBlank(message = "Name cannot be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(unique = true)
    String name
    
    @NotBlank(message = "Description cannot be blank")
    @Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters")
    @Column(columnDefinition = "TEXT")
    String description
    
    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Column(precision = 10, scale = 2)
    BigDecimal price
    
    @NotNull(message = "Quantity cannot be null")
    @Min(value = 0L, message = "Quantity cannot be negative")
    Integer quantity
    
    @NotBlank(message = "Category cannot be blank")
    String category
    
    @Column(nullable = false)
    Boolean active = true
    
    Date dateCreated = new Date()
    Date lastUpdated = new Date()
    
    @PreUpdate
    void preUpdate() {
        lastUpdated = new Date()
    }
    
    // Validate category values
    @AssertTrue(message = "Category must be one of: ELECTRONICS, CLOTHING, BOOKS, HOME, SPORTS")
    boolean isCategoryValid() {
        return category in ['ELECTRONICS', 'CLOTHING', 'BOOKS', 'HOME', 'SPORTS']
    }
}
