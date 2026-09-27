package io.droidnest.android_mvi.feature.products.presentation

import app.cash.turbine.ReceiveTurbine

/** A presenter may emit between two state writes of one step; skip to the state under test. */
internal suspend fun <T> ReceiveTurbine<T>.awaitItemMatching(predicate: (T) -> Boolean): T {
    while (true) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
}
