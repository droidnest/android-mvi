package io.droidnest.android_mvi.feature.history.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.history.recorder.HistoryProductViewRecorder

@Module
@InstallIn(SingletonComponent::class)
internal interface HistoryApiModule {

    @Binds
    fun bindProductViewRecorder(historyProductViewRecorder: HistoryProductViewRecorder): ProductViewRecorder
}
