package io.droidnest.android_mvi.feature.posts.domain

import io.droidnest.android_mvi.feature.posts.domain.model.Post
import io.droidnest.android_mvi.feature.posts.domain.model.PostId

fun aPost(
    id: Int = 1,
    authorId: Int = 10,
    title: String = "title $id",
    body: String = "body $id",
) = Post(id = PostId(id), authorId = authorId, title = title, body = body)
