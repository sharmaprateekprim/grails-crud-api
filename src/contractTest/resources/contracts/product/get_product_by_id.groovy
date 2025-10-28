package contracts.product

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "should return product by id"
    
    request {
        method GET()
        urlPath("/api/products/1")
        headers {
            contentType(applicationJson())
        }
    }
    
    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body([
            id: 1,
            name: anyNonBlankString(),
            description: anyNonBlankString(),
            price: anyDouble(),
            quantity: anyPositiveInt(),
            category: anyOf("ELECTRONICS", "CLOTHING", "BOOKS", "HOME", "SPORTS"),
            active: anyBoolean(),
            dateCreated: anyIso8601WithOffset(),
            lastUpdated: anyIso8601WithOffset()
        ])
    }
}
