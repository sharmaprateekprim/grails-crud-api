package contracts.product

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "should create a new product"
    
    request {
        method POST()
        url "/api/products"
        headers {
            contentType(applicationJson())
        }
        body([
            name: "Contract Test Product",
            description: "This is a test product for contract testing",
            price: 29.99,
            quantity: 10,
            category: "ELECTRONICS",
            active: true
        ])
    }
    
    response {
        status CREATED()
        headers {
            contentType(applicationJson())
        }
        body([
            id: anyPositiveInt(),
            name: "Contract Test Product",
            description: "This is a test product for contract testing",
            price: 29.99,
            quantity: 10,
            category: "ELECTRONICS",
            active: true,
            dateCreated: anyIso8601WithOffset(),
            lastUpdated: anyIso8601WithOffset()
        ])
    }
}
