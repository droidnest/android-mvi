package io.droidnest.android_mvi.feature.posts.data.mapper

import io.droidnest.android_mvi.feature.posts.data.remote.dto.PostDto
import io.droidnest.android_mvi.feature.posts.domain.model.Post
import io.droidnest.android_mvi.feature.posts.domain.model.PostId

fun PostDto.toDomain(): Post = Post(
    id = PostId(id),
    authorId = userId,
    title = title.trim(),
    body = body.trim(),
)
