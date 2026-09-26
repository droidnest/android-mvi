package io.droidnest.android_mvi.core.presentation.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.LocaleDateTimeTextFormatter

@Module
@InstallIn(SingletonComponent::class)
abstract class FormatterModule {

    @Binds
    abstract fun bindDateTimeTextFormatter(impl: LocaleDateTimeTextFormatter): DateTimeTextFormatter
}
