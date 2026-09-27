package io.droidnest.android_mvi.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.BuildConfig
import io.droidnest.android_mvi.core.data.network.BaseUrl

@Module
@InstallIn(SingletonComponent::class)
object EnvironmentModule {

    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = BuildConfig.BASE_URL
}
