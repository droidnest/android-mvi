package io.droidnest.android_mvi.feature.posts.domain.repository

import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.posts.domain.model.Post
import kotlinx.coroutines.CompletableDeferred

class FakePostsRepository : PostsRepository {

    var result: DomainResult<List<Post>, DataError> = DomainResult.Success(emptyList())

    /** When set, [fetchPosts] suspends until it is completed — lets tests observe in-flight states. */
    var gate: CompletableDeferred<Unit>? = null

    var fetchCount = 0
        private set

    override suspend fun fetchPosts(): DomainResult<List<Post>, DataError> {
        fetchCount++
        gate?.await()
        return result
    }
}
