package io.droidnest.android_mvi.feature.posts.domain.model

@JvmInline
value class PostId(val value: Int) {
    init {
        require(value > 0) { "PostId must be positive, was $value" }
    }
}
