package io.droidnest.android_mvi.core.presentation.text

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource

/** Text resolved from resources at render time, so ViewModels never hold localized strings. */
@Immutable
data class UiText(@param:StringRes val resId: Int, val args: List<Any> = emptyList())

@Composable
fun UiText.asString(): String = stringResource(resId, *args.toTypedArray())

fun UiText.asString(resources: Resources): String = resources.getString(resId, *args.toTypedArray())
