package io.droidnest.android_mvi.feature.posts.data.remote

import io.droidnest.android_mvi.feature.posts.data.remote.dto.PostDto
import retrofit2.http.GET

interface PostsApiService {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}
