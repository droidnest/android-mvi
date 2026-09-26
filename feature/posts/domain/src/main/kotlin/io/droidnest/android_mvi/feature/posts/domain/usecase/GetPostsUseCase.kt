package io.droidnest.android_mvi.feature.posts.domain.usecase

import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.map
import io.droidnest.android_mvi.feature.posts.domain.model.Post
import io.droidnest.android_mvi.feature.posts.domain.repository.PostsRepository
import javax.inject.Inject

/** Returns the readable posts, newest first: posts without a title are not shown to the user. */
class GetPostsUseCase @Inject constructor(
    private val postsRepository: PostsRepository,
) {
    suspend operator fun invoke(): DomainResult<List<Post>, DataError> =
        postsRepository.fetchPosts().map { posts ->
            posts
                .filter { it.title.isNotBlank() }
                .sortedByDescending { it.id.value }
        }
}
