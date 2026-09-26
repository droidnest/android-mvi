package io.droidnest.android_mvi.feature.posts.domain.model

data class Post(
    val id: PostId,
    val authorId: Int,
    val title: String,
    val body: String,
)
