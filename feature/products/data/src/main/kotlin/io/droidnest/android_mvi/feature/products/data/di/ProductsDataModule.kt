package io.droidnest.android_mvi.feature.products.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.feature.products.data.remote.ProductsApiService
import io.droidnest.android_mvi.feature.products.data.repository.ProductsRepositoryImpl
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProductsDataModule {

    @Binds
    abstract fun bindProductsRepository(impl: ProductsRepositoryImpl): ProductsRepository

    companion object {
        @Provides
        @Singleton
        fun provideProductsApiService(retrofit: Retrofit): ProductsApiService =
            retrofit.create(ProductsApiService::class.java)
    }
}
