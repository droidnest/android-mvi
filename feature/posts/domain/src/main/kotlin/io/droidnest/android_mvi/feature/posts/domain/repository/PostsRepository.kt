package io.droidnest.android_mvi.feature.posts.domain.repository

import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.posts.domain.model.Post

interface PostsRepository {
    suspend fun fetchPosts(): DomainResult<List<Post>, DataError>
}
