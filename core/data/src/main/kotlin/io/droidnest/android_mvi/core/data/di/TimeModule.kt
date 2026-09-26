package io.droidnest.android_mvi.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.core.data.time.SystemTimeProvider
import io.droidnest.android_mvi.core.domain.time.TimeProvider

@Module
@InstallIn(SingletonComponent::class)
abstract class TimeModule {

    @Binds
    abstract fun bindTimeProvider(impl: SystemTimeProvider): TimeProvider
}
