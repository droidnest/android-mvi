package io.droidnest.android_mvi.feature.posts.data.repository

import io.droidnest.android_mvi.core.data.dispatcher.IoDispatcher
import io.droidnest.android_mvi.core.data.safeApiCall
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.posts.data.mapper.toDomain
import io.droidnest.android_mvi.feature.posts.data.remote.PostsApiService
import io.droidnest.android_mvi.feature.posts.domain.model.Post
import io.droidnest.android_mvi.feature.posts.domain.repository.PostsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PostsRepositoryImpl @Inject constructor(
    private val postsApiService: PostsApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PostsRepository {

    override suspend fun fetchPosts(): DomainResult<List<Post>, DataError> = withContext(ioDispatcher) {
        safeApiCall { postsApiService.getPosts().map { it.toDomain() } }
    }
}
