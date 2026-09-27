package io.droidnest.android_mvi.feature.products.data.remote

import io.droidnest.android_mvi.feature.products.data.remote.dto.ProductDto
import io.droidnest.android_mvi.feature.products.data.remote.dto.ProductsResponse

class FakeProductsApiService : ProductsApiService {

    var products: List<ProductDto> = emptyList()
    var error: Throwable? = null

    var requestedLimit: Int? = null
        private set

    override suspend fun getProducts(limit: Int): ProductsResponse {
        requestedLimit = limit
        error?.let { throw it }
        return ProductsResponse(products = products.take(limit), total = products.size, skip = 0, limit = limit)
    }

    override suspend fun getProduct(id: Int): ProductDto {
        error?.let { throw it }
        return products.first { it.id == id }
    }
}
