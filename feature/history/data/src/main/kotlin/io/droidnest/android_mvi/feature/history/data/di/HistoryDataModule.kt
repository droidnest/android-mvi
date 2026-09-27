package io.droidnest.android_mvi.feature.history.data.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.feature.history.data.local.HistoryDao
import io.droidnest.android_mvi.feature.history.data.local.HistoryDatabase
import io.droidnest.android_mvi.feature.history.data.repository.HistoryRepositoryImpl
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HistoryDataModule {

    @Binds
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    companion object {
        @Provides
        @Singleton
        fun provideHistoryDatabase(@ApplicationContext context: Context): HistoryDatabase =
            Room.databaseBuilder(context, HistoryDatabase::class.java, HistoryDatabase.NAME).build()

        @Provides
        fun provideHistoryDao(historyDatabase: HistoryDatabase): HistoryDao = historyDatabase.historyDao()
    }
}
