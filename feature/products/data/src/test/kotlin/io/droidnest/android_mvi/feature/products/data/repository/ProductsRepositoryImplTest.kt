package io.droidnest.android_mvi.feature.products.data.repository

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.products.data.aProductDto
import io.droidnest.android_mvi.feature.products.data.remote.FakeProductsApiService
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ProductsRepositoryImplTest {

    private val productsApiService = FakeProductsApiService()

    private fun TestScope.createSut() = ProductsRepositoryImpl(
        productsApiService = productsApiService,
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )

    @Test
    fun `given api returns products, when fetching, then returns the first page mapped to domain`() = runTest {
        // Given
        productsApiService.products = listOf(aProductDto(id = 1), aProductDto(id = 2))

        // When
        val result = createSut().fetchProducts()

        // Then
        assertThat(result).isEqualTo(DomainResult.Success(listOf(aProduct(id = 1), aProduct(id = 2))))
        assertThat(productsApiService.requestedLimit).isEqualTo(30)
    }

    @Test
    fun `given api is unreachable, when fetching products, then returns network error`() = runTest {
        // Given
        productsApiService.error = IOException("offline")

        // When
        val result = createSut().fetchProducts()

        // Then
        assertThat(result).isEqualTo(DomainResult.Failure(DataError.Network))
    }

    @Test
    fun `given api has the product, when fetching it by id, then returns it mapped to domain`() = runTest {
        // Given
        productsApiService.products = listOf(aProductDto(id = 1), aProductDto(id = 2))

        // When
        val result = createSut().fetchProduct(ProductId(2))

        // Then
        assertThat(result).isEqualTo(DomainResult.Success(aProduct(id = 2)))
    }

    @Test
    fun `given api answers 404, when fetching a product, then returns not found error`() = runTest {
        // Given
        productsApiService.error = HttpException(Response.error<Any>(404, "".toResponseBody()))

        // When
        val result = createSut().fetchProduct(ProductId(99_999))

        // Then
        assertThat(result).isEqualTo(DomainResult.Failure(DataError.NotFound))
    }
}
