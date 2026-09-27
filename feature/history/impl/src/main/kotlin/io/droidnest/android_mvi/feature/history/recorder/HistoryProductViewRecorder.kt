package io.droidnest.android_mvi.feature.history.recorder

import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.history.domain.usecase.RecordProductViewUseCase
import javax.inject.Inject

/** The history-side implementation of the [ProductViewRecorder] contract published in `:feature:history:api`. */
internal class HistoryProductViewRecorder @Inject constructor(
    private val recordProductViewUseCase: RecordProductViewUseCase,
) : ProductViewRecorder {

    override suspend fun recordView(productView: ProductView) {
        recordProductViewUseCase(
            productId = productView.productId,
            title = productView.title,
            thumbnailUrl = productView.thumbnailUrl,
            price = productView.price,
        )
    }
}
