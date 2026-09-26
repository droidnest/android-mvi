package io.droidnest.android_mvi.core.domain.time

/** Source of the current time, injected so time-dependent logic stays testable. */
fun interface TimeProvider {
    fun nowMillis(): Long
}
