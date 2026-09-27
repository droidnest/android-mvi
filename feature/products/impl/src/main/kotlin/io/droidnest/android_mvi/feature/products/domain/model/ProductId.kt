package io.droidnest.android_mvi.feature.products.domain.model

@JvmInline
value class ProductId(val value: Int) {
    init {
        require(value > 0) { "ProductId must be positive, was $value" }
    }
}
