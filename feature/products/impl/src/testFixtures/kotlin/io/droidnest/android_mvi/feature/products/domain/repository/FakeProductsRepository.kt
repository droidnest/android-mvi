package io.droidnest.android_mvi.feature.products.domain.repository

import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import kotlinx.coroutines.CompletableDeferred

class FakeProductsRepository : ProductsRepository {

    var productsResult: DomainResult<List<Product>, DataError> = DomainResult.Success(emptyList())
    var productResult: DomainResult<Product, DataError> = DomainResult.Failure(DataError.NotFound)

    /** When set, fetches suspend until it is completed — lets tests observe in-flight states. */
    var gate: CompletableDeferred<Unit>? = null

    var fetchProductsCount = 0
        private set

    val fetchedProductIds = mutableListOf<ProductId>()

    override suspend fun fetchProducts(): DomainResult<List<Product>, DataError> {
        fetchProductsCount++
        gate?.await()
        return productsResult
    }

    override suspend fun fetchProduct(id: ProductId): DomainResult<Product, DataError> {
        fetchedProductIds += id
        gate?.await()
        return productResult
    }
}
