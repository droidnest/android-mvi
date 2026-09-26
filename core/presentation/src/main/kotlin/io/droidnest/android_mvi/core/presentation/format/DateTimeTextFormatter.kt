package io.droidnest.android_mvi.core.presentation.format

/** Formats epoch millis into user-facing text; injected so ViewModels stay locale-independent in tests. */
fun interface DateTimeTextFormatter {
    fun format(epochMillis: Long): String
}
