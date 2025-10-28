package contracts.product

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "should return list of products"
    
    request {
        method GET()
        url "/api/products"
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
            products: [
                [
                    id: anyPositiveInt(),
                    name: anyNonBlankString(),
                    description: anyNonBlankString(),
                    price: anyDouble(),
                    quantity: anyPositiveInt(),
                    category: anyOf("ELECTRONICS", "CLOTHING", "BOOKS", "HOME", "SPORTS"),
                    active: anyBoolean(),
                    dateCreated: anyIso8601WithOffset(),
                    lastUpdated: anyIso8601WithOffset()
                ]
            ],
            totalCount: anyPositiveInt(),
            page: anyPositiveInt(),
            size: anyPositiveInt()
        ])
    }
}
