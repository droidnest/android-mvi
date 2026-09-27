package io.droidnest.android_mvi.feature.products.presentation.detail

import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder

class FakeProductViewRecorder : ProductViewRecorder {

    val recordedProductViews = mutableListOf<ProductView>()

    override suspend fun recordView(productView: ProductView) {
        recordedProductViews += productView
    }
}
