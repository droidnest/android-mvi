package io.droidnest.android_mvi.feature.products.domain.repository

import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.model.ProductId

interface ProductsRepository {
    suspend fun fetchProducts(): DomainResult<List<Product>, DataError>

    /** Fails with [DataError.NotFound] when no product has this [id]. */
    suspend fun fetchProduct(id: ProductId): DomainResult<Product, DataError>
}
