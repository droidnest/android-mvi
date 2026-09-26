package io.droidnest.android_mvi.feature.notes.domain.model

@JvmInline
value class NoteId(val value: Long) {
    init {
        require(value > 0) { "NoteId must be positive, was $value" }
    }
}
