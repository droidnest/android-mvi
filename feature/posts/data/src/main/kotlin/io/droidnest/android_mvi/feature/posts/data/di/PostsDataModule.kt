package io.droidnest.android_mvi.feature.posts.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.feature.posts.data.remote.PostsApiService
import io.droidnest.android_mvi.feature.posts.data.repository.PostsRepositoryImpl
import io.droidnest.android_mvi.feature.posts.domain.repository.PostsRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PostsDataModule {

    @Binds
    abstract fun bindPostsRepository(impl: PostsRepositoryImpl): PostsRepository

    companion object {
        @Provides
        @Singleton
        fun providePostsApiService(retrofit: Retrofit): PostsApiService =
            retrofit.create(PostsApiService::class.java)
    }
}
