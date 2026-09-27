package io.droidnest.android_mvi.core.presentation.format

import io.droidnest.android_mvi.core.domain.Money

/** Formats [Money] for display; injected so ViewModel tests don't depend on the device locale. */
fun interface MoneyTextFormatter {
    fun format(money: Money): String
}
