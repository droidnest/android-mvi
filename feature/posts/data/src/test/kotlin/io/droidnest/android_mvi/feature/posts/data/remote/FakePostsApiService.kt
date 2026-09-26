package io.droidnest.android_mvi.feature.posts.data.remote

import io.droidnest.android_mvi.feature.posts.data.remote.dto.PostDto

class FakePostsApiService : PostsApiService {

    var posts: List<PostDto> = emptyList()
    var error: Throwable? = null

    override suspend fun getPosts(): List<PostDto> {
        error?.let { throw it }
        return posts
    }
}
