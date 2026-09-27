package io.droidnest.android_mvi.feature.history.api

/** Records that a product was opened. Bound by `:feature:history:impl`; callers only see this contract. */
fun interface ProductViewRecorder {
    suspend fun recordView(productView: ProductView)
}
