package io.droidnest.android_mvi.feature.posts.data

import io.droidnest.android_mvi.feature.posts.data.remote.dto.PostDto

fun aPostDto(
    id: Int = 1,
    userId: Int = 10,
    title: String = "title $id",
    body: String = "body $id",
) = PostDto(id = id, userId = userId, title = title, body = body)
