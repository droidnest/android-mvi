package io.droidnest.android_mvi.feature.posts.presentation.mapper

import io.droidnest.android_mvi.feature.posts.domain.model.Post
import io.droidnest.android_mvi.feature.posts.presentation.model.PostUiModel

private const val BODY_PREVIEW_MAX_LENGTH = 120
private const val ELLIPSIS = "…"

fun Post.toUiModel(): PostUiModel = PostUiModel(
    id = id.value,
    title = title.replaceFirstChar { it.uppercaseChar() },
    bodyPreview = body.toPreview(),
)

private fun String.toPreview(): String {
    val singleLine = replace('\n', ' ')
    if (singleLine.length <= BODY_PREVIEW_MAX_LENGTH) return singleLine
    return singleLine.take(BODY_PREVIEW_MAX_LENGTH).trimEnd() + ELLIPSIS
}
