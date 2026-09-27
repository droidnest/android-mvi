package io.droidnest.android_mvi.core.domain

/** An amount in minor units (cents); the currency is the catalogue's (USD). Never a floating-point value. */
@JvmInline
value class Money(val cents: Long) {
    init {
        require(cents >= 0) { "Money cannot be negative, was $cents" }
    }
}
