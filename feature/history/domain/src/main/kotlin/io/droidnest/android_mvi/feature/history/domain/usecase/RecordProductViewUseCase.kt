package io.droidnest.android_mvi.feature.history.domain.usecase

import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.domain.time.TimeProvider
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import javax.inject.Inject

/**
 * Records that a product was opened now. A product appears once in history, at the time of its
 * latest view, and history is capped at [MAX_ENTRIES] so it cannot grow without bound.
 */
class RecordProductViewUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(productId: Int, title: String, thumbnailUrl: String, price: Money) {
        val viewedProduct = ViewedProduct(
            productId = productId,
            title = title,
            thumbnailUrl = thumbnailUrl,
            price = price,
            viewedAtMillis = timeProvider.nowMillis(),
        )
        historyRepository.saveViewedProduct(viewedProduct, keepLatest = MAX_ENTRIES)
    }

    companion object {
        const val MAX_ENTRIES = 50
    }
}
