package io.droidnest.android_mvi.feature.products.data.repository

import io.droidnest.android_mvi.core.data.dispatcher.IoDispatcher
import io.droidnest.android_mvi.core.data.safeApiCall
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.products.data.mapper.toDomain
import io.droidnest.android_mvi.feature.products.data.remote.ProductsApiService
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProductsRepositoryImpl @Inject constructor(
    private val productsApiService: ProductsApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ProductsRepository {

    override suspend fun fetchProducts(): DomainResult<List<Product>, DataError> = withContext(ioDispatcher) {
        safeApiCall { productsApiService.getProducts(limit = PAGE_SIZE).products.map { it.toDomain() } }
    }

    override suspend fun fetchProduct(id: ProductId): DomainResult<Product, DataError> = withContext(ioDispatcher) {
        safeApiCall { productsApiService.getProduct(id.value).toDomain() }
    }

    private companion object {
        const val PAGE_SIZE = 30
    }
}
