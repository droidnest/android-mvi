package io.droidnest.android_mvi.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * The one-argument counterpart of `androidx.lifecycle.compose.dropUnlessResumed`: a destination
 * stops being resumed as soon as it navigates away, so a double tap cannot push the next screen twice.
 */
@Composable
fun <T> dropUnlessResumed(block: (T) -> Unit): (T) -> Unit {
    val lifecycleOwner = LocalLifecycleOwner.current
    return { value ->
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) block(value)
    }
}
