package io.droidnest.android_mvi.core.presentation.text

import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.presentation.R

fun DataError.toUiText(): UiText = when (this) {
    DataError.Network -> UiText(R.string.common_error_network)
    DataError.NotFound -> UiText(R.string.common_error_not_found)
    is DataError.Server -> UiText(R.string.common_error_server, listOf(code))
    DataError.Serialization -> UiText(R.string.common_error_unexpected)
}
