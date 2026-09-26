package io.droidnest.android_mvi.core.domain.time

class FakeTimeProvider(var nowMillis: Long = 1_000L) : TimeProvider {
    override fun nowMillis(): Long = nowMillis
}
