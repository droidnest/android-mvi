package io.droidnest.android_mvi.feature.products.data.remote

import io.droidnest.android_mvi.feature.products.data.remote.dto.ProductDto
import io.droidnest.android_mvi.feature.products.data.remote.dto.ProductsResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductsApiService {
    @GET("products")
    suspend fun getProducts(@Query("limit") limit: Int): ProductsResponse

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDto
}
