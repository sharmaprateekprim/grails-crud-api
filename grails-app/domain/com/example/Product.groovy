package com.example

import grails.rest.Resource

@Resource(uri = '/api/products', formats = ['json'])
class Product {
    
    String name
    String description
    BigDecimal price
    Integer quantity
    String category
    Boolean active = true
    Date dateCreated
    Date lastUpdated
    
    static constraints = {
        name blank: false, size: 2..100, unique: true
        description blank: false, size: 10..500
        price min: 0.01, scale: 2
        quantity min: 0
        category blank: false, inList: ['ELECTRONICS', 'CLOTHING', 'BOOKS', 'HOME', 'SPORTS']
        active nullable: false
        dateCreated nullable: true
        lastUpdated nullable: true
    }
    
    static mapping = {
        table 'products'
        version false
        id generator: 'identity'
        description type: 'text'
    }
    
    String toString() {
        return name
    }
}
